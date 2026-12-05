package com.offlinecodefixer.domain.engine

import com.offlinecodefixer.domain.model.Language

class RuleRegistry(rules: List<Rule>) {
    private val allRules: List<Rule> = rules
    private val byLanguage: Map<Language, List<Rule>> = rules.groupBy { it.language }
    private val byId: Map<String, Rule> = rules.associateBy { it.id }

    fun getAllRules(): List<Rule> = allRules
    fun getRulesFor(language: Language): List<Rule> = byLanguage[language].orEmpty()
    fun getRuleById(id: String): Rule? = byId[id]
}
