package com.offlinecodefixer.di

import com.offlinecodefixer.domain.engine.AnalysisOrchestrator
import com.offlinecodefixer.domain.engine.RuleRegistry
import com.offlinecodefixer.domain.engine.formatter.*
import com.offlinecodefixer.domain.engine.rules.common.UnbalancedBracketsRule
import com.offlinecodefixer.domain.engine.rules.common.UnclosedQuotesRule
import com.offlinecodefixer.domain.engine.rules.html.*
import com.offlinecodefixer.domain.engine.rules.java.*
import com.offlinecodefixer.domain.engine.rules.javascript.*
import com.offlinecodefixer.domain.engine.rules.json.*
import com.offlinecodefixer.domain.engine.rules.kotlin.*
import com.offlinecodefixer.domain.engine.rules.python.*
import com.offlinecodefixer.domain.engine.tokenizer.*
import com.offlinecodefixer.domain.model.Language
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RuleEngineModule {

    @Provides
    @Singleton
    fun provideRuleRegistry(): RuleRegistry {
        val pyTok = PythonTokenizer()
        val jsTok = JavaScriptTokenizer()
        val javaTok = JavaTokenizer()
        val ktTok = KotlinTokenizer()
        val jsonTok = JsonTokenizer()

        return RuleRegistry(
            listOf(
                UnbalancedBracketsRule(Language.PYTHON, pyTok),
                UnclosedQuotesRule(Language.PYTHON, pyTok),
                PythonMissingColonRule(),
                PythonIndentationRule(),
                PythonKeywordTypoRule(),
                PythonAssignmentInConditionRule(),
                PythonUnusedOrUndefinedRule(),
                PythonUnreachableCodeRule(),
                UnbalancedBracketsRule(Language.JAVASCRIPT, jsTok),
                UnclosedQuotesRule(Language.JAVASCRIPT, jsTok),
                JsMissingSemicolonRule(),
                JsLooseEqualityRule(),
                JsKeywordTypoRule(),
                JsUndefinedOrUnusedVarRule(),
                JsEmptyCatchAndUnreachableRule(),
                UnbalancedBracketsRule(Language.JAVA, javaTok),
                UnclosedQuotesRule(Language.JAVA, javaTok),
                JavaMissingSemicolonRule(),
                JavaAssignmentInConditionRule(),
                JavaKeywordTypoRule(),
                JavaUnusedImportRule(),
                JavaEmptyCatchAndUnreachableRule(),
                UnbalancedBracketsRule(Language.KOTLIN, ktTok),
                UnclosedQuotesRule(Language.KOTLIN, ktTok),
                KotlinKeywordTypoRule(),
                KotlinAssignmentInConditionRule(),
                KotlinUnusedImportOrVarRule(),
                KotlinEmptyCatchAndUnreachableRule(),
                UnbalancedBracketsRule(Language.JSON, jsonTok),
                UnclosedQuotesRule(Language.JSON, jsonTok),
                JsonTrailingCommaRule(),
                JsonSingleQuotesRule(),
                JsonUnquotedKeyRule(),
                JsonMissingCommaRule(),
                HtmlUnclosedTagRule(),
                HtmlUnquotedAttributeRule(),
                HtmlDeprecatedTagRule()
            )
        )
    }

    @Provides
    @Singleton
    fun provideAnalysisOrchestrator(registry: RuleRegistry): AnalysisOrchestrator =
        AnalysisOrchestrator(registry)

    @Provides
    @Singleton
    fun provideFormatterRegistry(): FormatterRegistry = FormatterRegistry(
        listOf(
            PythonFormatter(),
            BraceLanguageFormatter(Language.JAVASCRIPT),
            BraceLanguageFormatter(Language.JAVA),
            BraceLanguageFormatter(Language.KOTLIN),
            JsonFormatter(),
            HtmlFormatter()
        )
    )
}
