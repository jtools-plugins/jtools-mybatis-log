package com.lhstack.jtools.mybatis

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer
import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.codeInsight.daemon.LineMarkerProviders
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.ide.highlighter.XmlFileType
import com.intellij.lang.java.JavaLanguage
import com.intellij.lang.xml.XMLLanguage
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.IconLoader
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiIdentifier
import com.intellij.psi.PsiMethod
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.PsiSearchHelper
import com.intellij.psi.xml.XmlFile
import com.intellij.psi.xml.XmlTag
import com.intellij.psi.xml.XmlToken
import com.intellij.psi.xml.XmlTokenType

internal object MapperNavigation : LineMarkerProvider {
    private val languages = listOf(JavaLanguage.INSTANCE, XMLLanguage.INSTANCE)
    private val toSqlIcon by lazy { IconLoader.getIcon("/icons/mapperToSql.svg", MapperNavigation::class.java) }
    private val toMethodIcon by lazy { IconLoader.getIcon("/icons/mapperToMethod.svg", MapperNavigation::class.java) }

    fun setEnabled(project: Project, enabled: Boolean) {
        val state = PluginState.getInstance(project)
        if (state.isMapperNavigationEnabled() == enabled) return
        state.updateMapperNavigationEnabled(enabled)
        DaemonCodeAnalyzer.getInstance(project).restart()
    }

    fun install() = updateRegistration(install = true)

    fun uninstall() = updateRegistration(install = false)

    private fun updateRegistration(install: Boolean) {
        val providers = lineMarkerProviders()
        var changed = false
        for (language in languages) {
            val registered = providers.allForLanguage(language).any { it === this }
            if (registered == install) continue
            if (install) providers.addExplicitExtension(language, this)
            else providers.removeExplicitExtension(language, this)
            changed = true
        }
        if (changed) {
            ProjectManager.getInstance().openProjects.forEach { project ->
                DaemonCodeAnalyzer.getInstance(project).restart()
            }
        }
    }

    // IDEA 2017.1 exposes a field; recent versions expose an application service accessor.
    private fun lineMarkerProviders(): LineMarkerProviders {
        val type = LineMarkerProviders::class.java
        val accessor = try {
            type.getMethod("getInstance")
        } catch (_: NoSuchMethodException) {
            return LineMarkerProviders.INSTANCE
        }
        return type.cast(accessor.invoke(null))
    }

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? = null

    override fun collectSlowLineMarkers(
        elements: MutableList<PsiElement>,
        result: MutableCollection<LineMarkerInfo<*>>
    ) {
        val project = elements.firstOrNull()?.project ?: return
        if (DumbService.isDumb(project) || !PluginState.getInstance(project).isMapperNavigationEnabled()) return
        val lookup = MapperLookup(project)
        for (element in elements) {
            ProgressManager.checkCanceled()
            val marker = when (element) {
                is PsiIdentifier -> methodMarker(element, lookup)
                is XmlToken -> statementMarker(element, lookup)
                else -> null
            }
            if (marker != null) result.add(marker)
        }
    }

    private fun methodMarker(anchor: PsiIdentifier, lookup: MapperLookup): LineMarkerInfo<*>? {
        val method = anchor.parent as? PsiMethod ?: return null
        if (method.nameIdentifier != anchor) return null
        val mapper = method.containingClass?.takeIf { it.isInterface && !it.isAnnotationType } ?: return null
        val namespace = mapper.qualifiedName ?: return null
        val (targetMethod, statement) = lookup.findPair(namespace, method.name) ?: return null
        if (targetMethod != method) return null
        return NavigationGutterIconBuilder.create(toSqlIcon)
            .setTarget(statement)
            .setTooltipText("跳转到 Mapper XML SQL (Go to Mapper XML SQL)")
            .createLineMarkerInfo(anchor)
    }

    private fun statementMarker(anchor: XmlToken, lookup: MapperLookup): LineMarkerInfo<*>? {
        if (anchor.tokenType != XmlTokenType.XML_START_TAG_START) return null
        val statement = anchor.parent as? XmlTag ?: return null
        val id = statement.statementId() ?: return null
        val root = (statement.containingFile as? XmlFile)?.rootTag ?: return null
        if (statement.parentTag != root) return null
        val namespace = root.mapperNamespace() ?: return null
        val (method, targetStatement) = lookup.findPair(namespace, id) ?: return null
        if (targetStatement != statement) return null
        return NavigationGutterIconBuilder.create(toMethodIcon)
            .setTarget(method)
            .setTooltipText("跳转到 Mapper 方法 (Go to Mapper Method)")
            .createLineMarkerInfo(anchor)
    }
}

// Both directions use the same project scope and the same uniqueness check.
private class MapperLookup(private val project: Project) {
    private val scope = GlobalSearchScope.projectScope(project)
    private val xmlScope = GlobalSearchScope.getScopeRestrictedByFileTypes(scope, XmlFileType.INSTANCE)
    // Reuse index results for all statements in a namespace during this highlighting pass only.
    private val classes = mutableMapOf<String, List<PsiClass>>()
    private val statements = mutableMapOf<String, Map<String, List<XmlTag>>>()

    fun findPair(namespace: String, id: String): Pair<PsiMethod, XmlTag>? {
        val mapper = classes.getOrPut(namespace) {
            JavaPsiFacade.getInstance(project).findClasses(namespace, scope).toList()
        }.singleOrNull()?.takeIf { it.isInterface && !it.isAnnotationType } ?: return null
        val method = mapper.findMethodsByName(id, false).singleOrNull() ?: return null
        val statement = statements.getOrPut(namespace) {
            val simpleName = mapper.name ?: return null
            findStatements(namespace, simpleName)
        }[id]?.singleOrNull() ?: return null
        return method to statement
    }

    private fun findStatements(namespace: String, simpleName: String): Map<String, List<XmlTag>> {
        val matches = mutableMapOf<String, MutableList<XmlTag>>()
        PsiSearchHelper.SERVICE.getInstance(project).processAllFilesWithWordInText(simpleName, xmlScope, { file ->
            val root = (file as? XmlFile)?.rootTag
            if (root?.mapperNamespace() == namespace) {
                for (tag in root.subTags) {
                    val id = tag.statementId() ?: continue
                    matches.getOrPut(id) { mutableListOf() }.add(tag)
                }
            }
            true
        }, true)
        return matches
    }
}

private fun XmlTag.mapperNamespace(): String? =
    getAttributeValue("namespace")?.takeIf { name == "mapper" && it.isNotBlank() }

private val statementTags = setOf("select", "insert", "update", "delete")

private fun XmlTag.statementId(): String? =
    getAttributeValue("id")?.takeIf { name in statementTags && it.isNotBlank() }
