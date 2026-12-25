package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.BaseCardPrintTests;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Premiere and A New Hope text states that play differently from the current card (docs/legacy-versions.md, "Text
 * states"): exact text (read from the card scan or errata image), label, dates, and that each is the same card as its
 * bare id. The played tests are in PremiereNewHopePrintedLightGameplayTests and PremiereNewHopePrintedDarkGameplayTests.
 */
public class PremiereNewHopePrintedTextStatesTests {
    /** id, label, printed on, superseded on, text (location: the text of the one side that has it). */
    private static final String[][] STATES = {
        {"1_11o", "Printed", "1995, 12, 1", "1998, 11, 1", "Once during battle, may use 1 Force to cancel your previous destiny and draw again. Adds 2 to power of any starship he pilots. On Millennium Falcon, also adds 2 to maneuver and may draw one battle destiny if not able to otherwise."},
        {"1_33o", "Printed", "1995, 12, 1", "1998, 11, 1", "Where present, during your control phase, may use 1 Force to target an opponent's vehicle or droid for 'purchase.' Draw destiny. If destiny > target's destiny number, 'pay' (use) Force equal to target's deploy number and take target."},
        {"1_36o", "Printed", "1995, 12, 1", "1998, 11, 1", "Deploy on any starship at a system where a related docking bay site is on table. Adds 1 to hyperspeed, power and maneuver."},
        {"1_203o", "Printed", "1995, 12, 1", "1998, 11, 1", "Deploy on any starship at a system where a related docking bay site is on table. Adds 1 to hyperspeed, power and maneuver."},
        {"1_37o", "Printed", "1995, 12, 1", "2002, 1, 29", "Use 1 Force to deploy on any exterior Tatooine site. Cannot be moved. When activating Force, the first card may be drawn directly into your hand. If a Vaporator is on the table, the second card may also be drawn directly into your hand."},
        {"1_48o", "Printed", "1995, 12, 1", "1998, 11, 1", "If both players have a character with a weapon at same site, deploy on the opponent's character during any control phase (even opponent's control phase). Character loses weapon, is power -1 and may no longer carry weapons. (Immune to Alter.)"},
        {"1_214o", "Printed", "1995, 12, 1", "1998, 11, 1", "If both players have a character with a weapon at same site, deploy on that opponent's character during any control phase (even opponent's control phase). Character loses weapon, is power -1 and may no longer carry weapons. (Immune to Alter.)"},
        {"1_49o", "Printed", "1995, 12, 1", "1998, 11, 1", "Deploy on any non-pilot character (except droids) to give that character pilot [Pilot] skill. Adds 2 to power of any starship that character pilots. OR Deploy on any pilot. Adds 1 to power of any starship that character pilots. (Immune to Alter.)"},
        {"1_209o", "Printed", "1995, 12, 1", "1998, 11, 1", "Deploy on any non-pilot character (except droids) to give that character pilot [Pilot] skill. Adds 2 to power of any starship that character pilots. OR Deploy on any pilot. Adds 1 to power of any starship that character pilots. (Immune to Alter.)"},
        {"1_59o", "Printed", "1995, 12, 1", "2023, 7, 30", "Deploy on a Death Star site where a Stormtrooper was just lost. Target one of your characters not on Death Star. When target reaches Utinni Effect, steal 'armor'. Character gains spy skill, power +2, forfeit +2 and immunity to weapon destiny < 6."},
        {"1_75o", "Printed", "1995, 12, 1", "1998, 11, 1", "During a battle at any system, target one starship by combining the destiny draws of two or more of your starship weapons at same system."},
        {"1_79o", "Printed", "1995, 12, 1", "2023, 7, 30", "Save all characters, weapons, and devices aboard any just-lost capital starship. Relocate them to any planet site."},
        {"1_245o", "Printed", "1995, 12, 1", "2023, 7, 30", "Unless Tarkin is aboard, save all characters, weapons and devices aboard any just-lost capital starship. Relocate them to any one planet site or to one of your capital starships."},
        {"1_88o", "Printed", "1995, 12, 1", "1998, 11, 1", "Cancel a battle just initiated at any system by moving all your starships there away (at normal use of the Force)."},
        {"1_88d", "D-E1", "1998, 11, 1", "2023, 7, 30", "Cancel a battle just initiated at any system or sector by moving all your starships and vehicles there away."},
        {"1_97o", "Printed", "1995, 12, 1", "1998, 11, 1", "Any or all of your characters at one site may attempt to hire transport to any one other site. Draw destiny to determine Nabrun's asking price. Accept transport by using that much Force. Decline transport and Nabrun leaves (to Lost Pile)."},
        {"1_243o", "Printed", "1995, 12, 1", "1998, 11, 1", "Any or all of your characters at one site may attempt to hire transport to any one other site. Draw destiny to determine Elis' asking price. Accept transport by using that much Force. Decline transport and Elis' leaves (to Lost Pile)."},
        {"1_117o", "Printed", "1995, 12, 1", "2023, 7, 30", "Sacrifice (forfeit) a droid to cancel all attrition against you at same site this turn. OR Re-target an opponent's weapon to one of your droids at same site. If droid is lost, use original target's forfeit number."},
        {"1_123o", "Printed", "1995, 12, 1", "2002, 1, 29", "If you control, Force Drain +1 here and all captured characters on Death Star are released."},
        {"1_160o", "Printed", "1995, 12, 1", "2023, 7, 30", "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase (like a character) at normal use of the Force. When at same location as Tagge or warrior of ability < 3, choose one to be immediately lost. Seeker also lost."},
        {"1_161o", "Printed", "1995, 12, 1", "2023, 7, 30", "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase (like a character) at normal use of the Force. When at same location as Tarkin or alien of ability < 3, choose one to be immediately lost. Seeker also lost."},
        {"1_316o", "Printed", "1995, 12, 1", "2023, 7, 30", "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When at same location as Han or alien of ability < 3, choose one to be immediately lost. Seeker also lost."},
        {"1_321o", "Printed", "1995, 12, 1", "2002, 1, 29", "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When at same location as Luke or pilot of ability < 3, choose one to be immediately lost. Seeker also lost."},
        {"1_321d", "D-E1", "2002, 1, 29", "2023, 7, 30", "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When at same location as Luke of ability < 4 or pilot of ability <3, choose one to be immediately lost. Seeker also lost."},
        {"1_164o", "Printed", "1995, 12, 1", "1998, 11, 1", "Deploy -2 if at least two Imperial starships on table. Rebel pilots at same system with Motti have forfeit -1. Adds 2 to power of any starship he pilots."},
        {"1_175o", "Printed", "1995, 12, 1", "2023, 7, 30", "Power +1 for each droid present, except power droids. * Destiny equals zero, but if drawn as a battle destiny where you have less power than opponent, your total power present is doubled (once per battle)."},
        {"1_187o", "Printed", "1995, 12, 1", "1998, 11, 1", "During your control phase may cause opponent to reveal entire hand by using X Force, where X = number of cards in opponent's hand. All unique (•) male Rebels or unique (•) male aliens there are lost."},
        {"1_188o", "Printed", "1995, 12, 1", "2023, 7, 30", "Deploy on any character targeted by an Utinni Effect. Move 'mouse' droid, instead of that character, to pick up Utinni Effect and bring back to be fulfilled or canceled. Landspeed = 3. Upon delivery, 'mouse' droid returns to your hand."},
        {"1_195o", "Printed", "1995, 12, 1", "2002, 1, 29", "Twice each turn during your control phase, you may use 2 Force to draw 2 destiny for 2 chances at a destiny = 2. If successful, may steal or destroy up to 2 weapons or 2 devices present. (Sisters are targeted as one character, but require double Force to move.)"},
        {"1_199o", "Printed", "1995, 12, 1", "1998, 11, 1", "Deploy on an Imperial Blaster or Blaster Rifle. Where present during battle, scope allows that weapon to target any character or vehicle at an adjacent site."},
        {"1_199d", "D-E1", "1998, 11, 1", "2018, 7, 8", "Deploy on your Imperial Blaster or Blaster Rifle. Scope allows that weapon to target at an adjacent site."},
        {"1_199o1", "PC-E1", "2018, 7, 8", "2022, 4, 21", "Deploy on your non-[Permanent Weapon] blaster. Scope allows that weapon to target at an adjacent site."},
        {"1_211o", "Printed", "1995, 12, 1", "1998, 11, 1", "Deploy on your side of table. At any time, you may move one of your character weapons from any site to the Blaster Rack. During your deploy phase, weapon may be re-deployed for an expenditure of Force equal to the weapon's deploy cost."},
        {"1_212o", "Printed", "1995, 12, 1", "2023, 7, 30", "Select one site under \"nighttime conditions.\" Target every character there (except droids) and draw one destiny each. If destiny > ability, character 'sleeps' (power, forfeit and ability = 0, \"game text\" unusable) until the end of your next turn, then lose Effect."},
        {"1_218o", "Printed", "1995, 12, 1", "1998, 11, 1", "Use 1 Force to attempt to knockout a starship's astromech or nav computer. Draw destiny. If destiny > 1, deploy on starship to reduce hyperspeed to zero."},
        {"1_265o", "Printed", "1995, 12, 1", "2023, 7, 30", "During a battle at any site, target one character or vehicle by combining the destiny draws of two or more of your weapons at same site."},
        {"1_270o", "Printed", "1995, 12, 1", "1998, 11, 1", "Target two starfighter's at same system (one Rebel, one Imperial). Each player draws destiny. Opponent totals destiny and starship's power. You total destiny, starship's power and starship's maneuver. Lowest total immediately loses starfighter."},
        {"1_271o", "Printed", "1995, 12, 1", "2002, 1, 29", "If Vader and Obi-Wan are at same site, use 1 Force to initiate a duel between them. Either Jedi is power +2 if they have a lightsaber. Loser of battle is out of play, and he (the same persona) may not be deployed for the remainder of game."},
        {"1_282o", "Printed", "1995, 12, 1", "2023, 7, 30", "Your starships may move here as a 'react' (if within range) at any time during the opponent's turn."},
        {"2_16o", "Printed", "1996, 7, 1", "1998, 11, 1", "Your characters with weapons may give them to this droid during your deploy phase, for free. RA-7 can carry (but not use) up to four weapons and redeploy to warriors present for free."},
        {"2_18o", "Printed", "1996, 7, 1", "1998, 11, 1", "When moving with a 'squad' of exactly three troopers and/or Rebel Guards, all four move for 1 Force. Your troopers and Rebel Guards at same site are forfeit +1. Rebel Guards may move with Rebel Squad Leader (at normal use of the Force)."},
        {"2_25o", "Printed", "1996, 7, 1", "2023, 7, 30", "Deploy on any astromech droid. Cancels Lateral Damage, an exploding Program Trap or the effects of an Ion Cannon where present. Also, if deployed on R2-D2, may cancel a battle where present at a site, after which extinguisher is lost."},
        {"2_27o", "Printed", "1996, 7, 1", "1998, 11, 1", "Use 1 Force to deploy on any starship. If opponent just initiated a battle at same system, you may 'react' by deploying cards (at normal use of the Force) to that system."},
        {"2_31o", "Printed", "1996, 7, 1", "1998, 11, 1", "Deploy on Superlaser. To fire Superlaser at a planet, opponent must first 'charge' it by accumulating 8 Force cards here. When fired, Effect is canceled. If Effect canceled, accumulated Force is placed in Used Pile."},
        {"2_32o", "Printed", "1996, 7, 1", "2023, 7, 30", "Use 1 Force to attempt to eliminate a starfighter's permanent pilot. Draw destiny. If destiny > 2, deploy on starfighter to remove permanent pilot. May now add 1 pilot. Must have pilot aboard to use power, maneuver or hyperspeed. (Immune to Alter.)"},
    };

    private static LocalDate date(String text) {
        String[] parts = text.split(", ");
        return LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    private static String text(SwccgCardBlueprint card) {
        if (card.getGameText() != null)
            return card.getGameText();
        return card.getLocationLightSideGameText() != null && !card.getLocationLightSideGameText().isEmpty()
                ? card.getLocationLightSideGameText() : card.getLocationDarkSideGameText();
    }

    @Test
    public void PrintedTextStatesHaveTheirTextAndAreTheSameCardAsTheBareCard() {
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        for (String[] row : STATES) {
            String id = row[0];
            SwccgCardBlueprint state = library.getSwccgoCardBlueprint(id);
            SwccgCardBlueprint bare = library.getSwccgoCardBlueprint(TextState.currentIdOf(id));
            assertEquals(id, row[4], text(state));
            assertNotEquals(id, text(bare), text(state));
            assertEquals(id, TextState.currentIdOf(id), state.getTextState().currentId());
            assertEquals(id, row[1], state.getTextState().label());
            assertEquals(id, date(row[2]), state.getTextState().printedOn());
            assertEquals(id, date(row[3]), state.getTextState().supersededOn());
            assertNull(id, bare.getTextState());
            assertEquals(id, bare.getTitle(), state.getTitle());
            BaseCardPrintTests.assertPrintedUniqueness(bare, state);
            assertEquals(id, bare.getSide(), state.getSide());
            assertEquals(id, bare.getCardTypes(), state.getCardTypes());
            assertEquals(id, bare.getRarity(), state.getRarity());
            assertEquals(id, bare.getExpansionSet(), state.getExpansionSet());
            BaseCardPrintTests.assertPrintedLore(bare, state);
            assertEquals(id, bare.getDestiny(), state.getDestiny());
            assertTrue(id, GameUtils.getFullName(state).endsWith("[" + row[1] + "]"));
            assertTrue(id, bare.getClass().isInstance(state));
        }
    }
}
