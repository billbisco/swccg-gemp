package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.BaseCardPrintTests;
import com.gempukku.swccgo.common.Keyword;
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
 * Decipher texts of Cloud City through Coruscant and the Official Tournament Sealed Deck that play differently from the
 * current card: exact text, dates and the same card as the bare printing. Text from the printed face (wiki.swccg.com
 * Decipher archive image) or, for 7_4d, the Decipher Glossary Supplement. Played tests: PrintedRulesCloudCityTests,
 * PrintedRulesJabbasPalaceTests and PrintedRulesLateSetsTests.
 */
public class PrintedRulesTextStatesTests {

    /** id, label, printed on, superseded on, game text. */
    private static final String[][] STATES = {
            {"5_26o", "Printed", "1997-11-1", "2002-1-29",
                    "Deploy on C-3PO. Eyes In The Dark, The Professor, Mantellian Savrip and Hopping Mad are immune to Alter. Also, at the end of every turn, unless C-3PO is present with a Wookiee, you may examine the cards in your Used Pile. (Immune to Alter.)"},
            {"5_48o", "Printed", "1997-11-1", "2022-1-11",
                    "If any gambler is defending a battle alone at a site, add one battle destiny (draw two destiny and choose one). OR If your Lando is defending a battle alone at a site, add two battle destiny (draw three destiny and choose two)."},
            {"5_50o", "Printed", "1997-11-1", "1998-11-1",
                    "USED: During a battle at a site, instead of firing one of your character weapons at a target, cause that target to be power -4 until end of turn. LOST: During a battle at a site, before battle destiny is drawn, use 3 Force to cancel one battle destiny."},
            {"5_65o", "Printed", "1997-11-1", "2002-1-29",
                    "If one of your characters was just targeted during a battle, use 3 Force to cancel the targeting. OR Cancel Double Back or Res Luk Ra'auf."},
            {"5_91o", "Printed", "1997-11-1", "1998-11-1",
                    "Adds 3 to power of any starship he pilots. On Slave I, also adds 2 to maneuver and draws one battle destiny if not able to otherwise. When escorting a captive, captive is forfeit +5. May 'fly' (landspeed = 3). Immune to attrition < 3."},
            {"5_110o", "Printed", "1997-11-1", "2013-4-16",
                    "Deploy on opponent's side of table. During opponent's deploy phase, opponent must choose to deploy a card with ability or lose 2 Force. Effect lost if opponent has more cards with ability on table than you. (Immune to Alter.)"},
            {"5_123o", "Printed", "1997-11-1", "2013-4-16",
                    "Deploy on a prison. When one of your troopers delivers a captive here, you may search your Lost Pile, take any one card into hand and then lose Effect."},
            {"5_139o", "Printed", "1997-11-1", "1998-11-1",
                    "USED: During a battle at a site, instead of firing one character weapon, cause one opponent's character present to be power -4 until end of turn. LOST: During a battle at a site, before battle destiny is drawn, use 3 Force to cancel one battle destiny."},
            {"5_142o", "Printed", "1997-11-1", "2002-1-29",
                    "USED: Cancel an attempt to target a Dark Jedi with a character weapon. LOST: If one of your characters was just targeted during a battle, use 3 Force to cancel the targeting."},
            {"6_1o", "Printed", "1998-4-29", "2002-1-29",
                    "May cancel Torture, Aiiii! Aaa! Agggggggggg! or Sonic Bombardment targeting a character at same site. If with any imprisoned captives during your turn, may draw destiny; if destiny > 3, randomly select one captive there to be released."},
            {"6_10o", "Printed", "1998-4-29", "1998-11-1",
                    "Power +2 at Mos Eisley, any mobile site or any docking bay. Adds 2 to power of any starship he pilots. When playing sabacc, may use clone cards to 'clone' his own destiny number."},
            {"6_12o", "Printed", "1998-4-29", "2013-4-16",
                    "Power +3 at same site as any Imperial. Allows Plastoid Armor to deploy on any Rebel or alien at same mobile site (as if 'stolen'); that armor is not unique and is immune to Alter for remainder of game."},
            {"6_33o", "Printed", "1998-4-29", "1998-11-1",
                    "While on Cloud City, adds 1 to your Force drains at related sites and adds 4 to destiny of your miners drawn for battle destiny. During your deploy phase, may deploy one non-unique Rebel to same Cloud City site from Reserve Deck; reshuffle."},
            {"6_42o", "Printed", "1998-4-29", "1998-11-1",
                    "Deploys only on Tatooine. Adds 2 to power of any starship he pilots. Once per game, Undercover may deploy on Tamtel from Reserve Deck; reshuffle. While at a site you control, Rebels are immune to None Shall Pass at that site."},
            {"6_66o", "Printed", "1998-4-29", "2002-1-29",
                    "Target one creature or up to two characters that just initiated an attack or battle against you at Back Door, Rancor Pit, Tatooine: Jabba's Palace or any docking bay. Draw destiny. Target(s) immediately lost if destiny +2 > defense value or total ability."},
            {"6_124o", "Printed", "1998-4-29", "2002-1-29",
                    "When on Tatooine, may cancel any result of Krayt Dragon Bones. While at Audience Chamber, all your Tusken Raiders are power = 3, forfeit +2 and not limited to four per site."},
            {"6_125o", "Printed", "1998-4-29", "1998-11-1",
                    "Deploys free to your [Independent] starship. Adds 2 to power of any starship he pilots. When with Lieutenant Tanbris in a battle at a system, adds 2 to each of your battle destiny draws."},
            {"6_132o", "Printed", "1998-4-29", "2002-1-29",
                    "Deploys only on Tatooine. May fire one weapon during your control phase (at double use of the Force). May use 2 Force to 'assassinate' any character 'hit' by Weequay Marksman (victim is immediately lost)."},
            {"7_4d", "D-E1", "2002-1-29", "2017-5-31",
                    "Deploys only on Tatooine. When in a duel, adds 2 to your total. Once per turn, if a battle just ended, may 'revive' (place here from Lost Pile) your character forfeited from same site this turn. Immune to attrition < 5."},
            {"7_159o", "Printed", "1998-11-1", "2013-4-16",
                    "Deploy on your B-wing, Z-95, YT-class freighter or Falcon. May target a capital starship for free. Draw destiny. Add 3 if that capital starship was targeted by another weapon this turn. Target hit if total destiny > defense value. After firing, place Missile in Used Pile."},
            {"12_50o", "Printed", "2001-8-8", "2013-4-16",
                    "Use 3 Force to deploy on table. If you just forfeited all your cards that participated in a battle opponent initiated, you may place this Effect out of play to cancel all remaining battle damage. (Immune to Alter.)"},
            {"12_136o", "Printed", "2001-8-8", "2013-4-16",
                    "Use 3 Force to deploy on table. If you just forfeited all your cards that participated in a battle opponent initiated, you may place this Effect out of play to cancel all remaining battle damage. (Immune to Alter.)"},
            {"106_6o", "Printed", "1998-5-1", "2017-5-31",
                    "Deploys free to same site as a Rebel leader. Adds 1 to power of one non-unique Rebel warrior present. When forfeited at same site as a Rebel 'veteran' (a leader or non-recruit trooper), also satisfies all remaining attrition against you."},
            {"106_16o", "Printed", "1998-5-1", "2017-5-31",
                    "Deploys free to same site as an Imperial leader. Adds 1 to power of one non-unique Imperial warrior present. When forfeited at same site as an Imperial 'veteran' (a leader or non-cadet trooper), also satisfies all remaining attrition against you."},
    };

    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    private static LocalDate date(String date) {
        String[] parts = date.split("-");
        return LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    @Test
    public void EveryStateHasItsPublishedTextDatesAndTheBareCardsIdentityAndStats() {
        for (String[] row : STATES) {
            String id = row[0];
            String bareId = id.substring(0, id.length() - 1);
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
            SwccgCardBlueprint bare = LIBRARY.getSwccgoCardBlueprint(bareId);

            assertEquals(id, row[4], card.getGameText());
            assertNotEquals(id, bare.getGameText(), card.getGameText());
            TextState state = card.getTextState();
            assertEquals(id, bareId, state.currentId());
            assertEquals(id, row[1], state.label());
            assertEquals(id, date(row[2]), state.printedOn());
            assertEquals(id, date(row[3]), state.supersededOn());
            assertEquals(id, bare.getTitle() + " [" + row[1] + "]", GameUtils.getFullName(card));

            assertNull(bareId, bare.getTextState());
            assertTrue(id, bare.getClass().isInstance(card));
            assertEquals(id, bare.getTitle(), card.getTitle());
            BaseCardPrintTests.assertPrintedUniqueness(bare, card);
            assertEquals(id, bare.getPersonas(), card.getPersonas());
            assertEquals(id, bare.getCardTypes(), card.getCardTypes());
            assertEquals(id, bare.getCardSubtype(), card.getCardSubtype());
            assertEquals(id, bare.getExpansionSet(), card.getExpansionSet());
            assertEquals(id, bare.getRarity(), card.getRarity());
            assertEquals(id, bare.getDestiny(), card.getDestiny());
            BaseCardPrintTests.assertPrintedLore(bare, card);
            for (Keyword keyword : Keyword.values())
                assertEquals(id + " " + keyword, bare.hasKeyword(keyword), card.hasKeyword(keyword));
        }
    }

    /** Clauses these current cards already played but their text left out. */
    @Test
    public void CurrentTextsNameTheClausesTheyPlay() {
        assertTrue(LIBRARY.getSwccgoCardBlueprint("10_28").getGameText().endsWith("cancel game text of one Rebel present for remainder of turn."));
        assertTrue(LIBRARY.getSwccgoCardBlueprint("7_139_BACK").getGameText().endsWith("Place out of play if Leia is lost from table."));
    }
}
