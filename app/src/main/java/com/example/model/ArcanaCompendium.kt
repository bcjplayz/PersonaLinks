package com.example.model

data class ArcanaCompendiumEntry(
  val arcanaKey: String,
  val roman: String,
  val displayTitle: String,
  val themes: List<String>,
  val description: String
) {
  val themesText: String
    get() = themes.joinToString(", ") + "."
}

object ArcanaCompendiumCatalog {
  const val GUIDE_TITLE = "Persona Social Link Arcana Guide"
  const val GUIDE_INTRO =
    "Each Arcana represents a different type of personal journey, relationship, personality or life lesson. " +
      "Social Links develop as the protagonist spends time with people, learns about their struggles and builds meaningful connections."

  val entries: List<ArcanaCompendiumEntry> = listOf(
    ArcanaCompendiumEntry(
      arcanaKey = "Fool",
      roman = "0",
      displayTitle = "0 — The Fool",
      themes = listOf("Beginnings", "potential", "freedom", "adventure", "new experiences"),
      description = "Represents people embarking on an unknown journey, discovering themselves and exploring new possibilities. Often associated with new beginnings, unlikely friendships and the potential for growth."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Magician",
      roman = "I",
      displayTitle = "I — The Magician",
      themes = listOf("Initiative", "talent", "confidence", "creativity", "ambition"),
      description = "Represents people with potential, natural abilities or aspirations who are learning to use their talents. Their journey often involves overcoming self-doubt and discovering what they're capable of."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Priestess",
      roman = "II",
      displayTitle = "II — The High Priestess",
      themes = listOf("Intelligence", "intuition", "knowledge", "independence", "understanding"),
      description = "Represents thoughtful and intelligent individuals who often struggle with expectations, emotional expression or understanding themselves. Their journey involves developing confidence in their own judgement."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Empress",
      roman = "III",
      displayTitle = "III — The Empress",
      themes = listOf("Nurturing", "compassion", "growth", "creativity", "care"),
      description = "Represents caring and supportive individuals who help others flourish. Often associated with motherhood, protection, creativity and learning to balance caring for others with caring for oneself."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Emperor",
      roman = "IV",
      displayTitle = "IV — The Emperor",
      themes = listOf("Leadership", "authority", "responsibility", "discipline", "structure"),
      description = "Represents people in positions of authority or those learning to take responsibility. Their journeys often involve understanding leadership, expectations and the importance of personal independence."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Hierophant",
      roman = "V",
      displayTitle = "V — The Hierophant",
      themes = listOf("Tradition", "guidance", "family", "teaching", "responsibility"),
      description = "Represents mentors, teachers and people who pass knowledge or values to others. Often explores family relationships, generational differences and the importance of guidance."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Lovers",
      roman = "VI",
      displayTitle = "VI — The Lovers",
      themes = listOf("Relationships", "choices", "affection", "identity", "personal values"),
      description = "Represents people navigating meaningful relationships and important personal decisions. Their journeys often involve discovering what they truly value and learning to understand themselves."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Chariot",
      roman = "VII",
      displayTitle = "VII — The Chariot",
      themes = listOf("Determination", "ambition", "competition", "perseverance", "self-discipline"),
      description = "Represents driven individuals who want to achieve something. Their journeys involve overcoming obstacles, controlling their impulses and discovering what success means to them."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Justice",
      roman = "VIII",
      displayTitle = "VIII — Justice",
      themes = listOf("Fairness", "truth", "morality", "responsibility", "consequences"),
      description = "Represents individuals concerned with right and wrong, justice and accountability. Their journeys often involve confronting difficult truths and learning that decisions have consequences."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Hermit",
      roman = "IX",
      displayTitle = "IX — The Hermit",
      themes = listOf("Solitude", "introspection", "isolation", "wisdom", "self-discovery"),
      description = "Represents withdrawn or independent individuals who struggle to connect with others. Their journeys involve overcoming isolation, finding confidence and discovering the value of human connection."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Fortune",
      roman = "X",
      displayTitle = "X — Fortune",
      themes = listOf("Fate", "opportunity", "change", "luck", "uncertainty"),
      description = "Represents individuals whose lives are shaped by unexpected circumstances, opportunities and changing fortunes. Their journeys often involve learning to accept uncertainty and take control of their future."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Strength",
      roman = "XI",
      displayTitle = "XI — Strength",
      themes = listOf("Courage", "determination", "inner strength", "compassion", "resilience"),
      description = "Represents people who demonstrate strength through their actions, patience or perseverance. Their journeys often involve overcoming personal struggles and discovering that true strength isn't always physical."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Hanged Man",
      roman = "XII",
      displayTitle = "XII — The Hanged Man",
      themes = listOf("Sacrifice", "perspective", "acceptance", "patience", "selflessness"),
      description = "Represents individuals who feel trapped by their circumstances or personal responsibilities. Their journeys involve changing their perspective, accepting difficult situations and discovering what they're willing to sacrifice."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Death",
      roman = "XIII",
      displayTitle = "XIII — Death",
      themes = listOf("Transformation", "endings", "rebirth", "change", "acceptance"),
      description = "Represents individuals experiencing major transitions in their lives. Their journeys involve letting go of the past, accepting change and discovering who they want to become."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Temperance",
      roman = "XIV",
      displayTitle = "XIV — Temperance",
      themes = listOf("Balance", "patience", "cooperation", "harmony", "understanding"),
      description = "Represents individuals trying to balance different aspects of their lives. Their journeys often involve understanding others, overcoming differences and finding harmony between competing responsibilities."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Devil",
      roman = "XV",
      displayTitle = "XV — The Devil",
      themes = listOf("Temptation", "obsession", "attachment", "dependence", "materialism"),
      description = "Represents individuals struggling with unhealthy attachments, desires or circumstances. Their journeys involve recognising what controls them and learning to overcome their limitations."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Tower",
      roman = "XVI",
      displayTitle = "XVI — The Tower",
      themes = listOf("Upheaval", "revelation", "sudden change", "instability", "rebuilding"),
      description = "Represents individuals whose lives are disrupted by unexpected events or the collapse of their expectations. Their journeys involve confronting reality and rebuilding their lives."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Star",
      roman = "XVII",
      displayTitle = "XVII — The Star",
      themes = listOf("Hope", "inspiration", "optimism", "renewal", "faith"),
      description = "Represents individuals who inspire hope or are searching for something to believe in. Their journeys involve recovering optimism, finding purpose and believing in a better future."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Moon",
      roman = "XVIII",
      displayTitle = "XVIII — The Moon",
      themes = listOf("Uncertainty", "fear", "imagination", "deception", "insecurity"),
      description = "Represents individuals struggling with their identity, insecurities or an unclear understanding of reality. Their journeys involve confronting fears and discovering the truth about themselves."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Sun",
      roman = "XIX",
      displayTitle = "XIX — The Sun",
      themes = listOf("Happiness", "optimism", "confidence", "success", "friendship"),
      description = "Represents cheerful and optimistic individuals who bring positivity to others. Their journeys often involve overcoming personal difficulties and learning to appreciate the happiness already present in their lives."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "Judgement",
      roman = "XX",
      displayTitle = "XX — Judgement",
      themes = listOf("Awakening", "redemption", "reflection", "purpose", "self-realisation"),
      description = "Represents individuals confronting their past and recognising the need for change. Their journeys involve self-reflection, accepting responsibility and discovering a new purpose."
    ),
    ArcanaCompendiumEntry(
      arcanaKey = "World",
      roman = "XXI",
      displayTitle = "XXI — The World",
      themes = listOf("Completion", "fulfilment", "achievement", "unity", "understanding"),
      description = "Represents the culmination of a journey. Associated with individuals who have reached an important stage of personal development, achieved fulfilment or discovered their place in the world."
    )
  )
}
