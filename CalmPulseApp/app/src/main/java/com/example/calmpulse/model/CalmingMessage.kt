package com.example.calmpulse.model

/** A short, calming text for the quiet mode screen: a [title] (large) and a gentle line under it ([subtitle]). */
data class CalmingMessage(val title: String, val subtitle: String)

/**
 * Messages shown on the quiet mode screen, one per visit (see `CalmPulseViewModel.nextCalmingMessage`).
 * Rules for new ones: short, warm, no demands and no "should" (the user is already overloaded), no exclamation marks.
 * The first one is also the default, so keep it as it is.
 */
val calmingMessages: List<CalmingMessage> = listOf(
    CalmingMessage("Take a slow breath", "You are safe. Nothing is needed from you right now."),
    CalmingMessage("You are enough", "Just as you are, right now."),
    CalmingMessage("You are doing well", "Taking a break is a good thing to do."),
    CalmingMessage("This will pass", "Feelings come and go, like waves."),
    CalmingMessage("There is no hurry", "Everything can wait while you rest."),
    CalmingMessage("You are not alone", "It is okay to need a quiet moment."),
    CalmingMessage("Let it be quiet", "You do not have to do anything at all."),
    CalmingMessage("One breath at a time", "That is all that is needed."),
    CalmingMessage("It is okay to pause", "You can slow down at any time."),
    CalmingMessage("You are in control", "You can step away from the noise."),
    CalmingMessage("Be gentle with yourself", "You are doing the best you can."),
    CalmingMessage("Nothing to fix", "Only a moment to rest."),
)
