package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.collection.LegacyCardPool;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Virtual Legacy, second batch of 24 December 2026: previews, Virtual Shields slips, shields whose card image and slip
 * print other stats, and the ids of the Players Committee card images. Expected texts and stats: the wiki article of each
 * printing, read from its slip or card image.
 */
public class LegacyBatchDec24SecondVersionsTests {
    /** current id, version id, label, printed on, superseded on, game text */
    private static final List<String[]> VERSIONS = List.of(
            new String[]{"1261_67", "2261_3067", "Preview", "2009-05-30", "2009-09-04", "Jabba's Prize is a Light Side card and does not count towards your deck limit (but subtracts one from the number of cards you may start under your Starting Effect). Reveal to opponent when deploying your Starting Effect. Deploys only at start of game if Jabba's Prize is at Security Tower (replaces opponent's Jabba's Prize imprisoned in Security Tower); otherwise place out of play. May not be placed in Reserve Deck. Jabba's Prize is a persona of Corran Horn only while on table. If Jabba's Prize was just released or leaves table, place it out of play. For remainder of game, you may not deploy [Maintenance] Falcon. While Jabba's Prize is at Audience Chamber, opponent's battle destiny draws there are +1."},
            new String[]{"1261_71", "2261_3071", "Preview", "2009-05-30", "2009-09-04", "[Pilot] 3. While piloting Red 5 or Rogue 1 (or armed with Luke's Lightsaber), may add one destiny to total power or attrition, and I Have You Now is canceled. When Luke leaves table, place all your cards on him in Used Pile. Immune to attrition < 4."},
            new String[]{"1261_82", "2261_3082", "Preview", "2009-05-30", "2009-09-04", "Deploy on table. Your vehicles with a pilot character or gunner aboard are not hit when 'thrown.' During your deploy phase, may reveal an unpiloted combat vehicle from hand to ▲ its matching pilot character (or vice versa) and deploy both simultaneously. Whenever you play Desperate Tactics, Lucky Shot, On Target, Rapid Fire, or Steady Aim, may draw top card from Reserve Deck. (Immune to Alter.)"},
            new String[]{"1261_40", "2261_4040", "Preview", "2009-05-30", "2009-09-04", "Deploy on table. While you have 12 or fewer cards in hand, opponent may not peek at or remove those cards (except with Grimtaash). Each Amidala stacked on a Political Effect is a senator. Once per turn, may ▲ [Virtual Set 3] Astromech Shortage or lose 2 Force to cancel a Political Effect. (Immune to Alter.)"},
            new String[]{"1261_47", "2261_47", "Preview", "2009-05-30", "2009-09-04", "USED: During opponent's deploy phase, ▼ an Imperial of ability < 3 (except an admiral) aboard your starship. LOST: If opponent just lost or forfeited a character from battle, use 1 Force. Character is captured instead (for remainder of turn, you may not deploy Bounty on that character)."},
            new String[]{"1283_9", "2283_9", "Preview", "2012-12-26", "2013-03-28", "Deploy on Carbonite Chamber. Once per game may use 3 Force to ▲ [Virtual Block 6] [Jabba's Palace] Boba Fett. While Jabba's Prize on Tatooine, once per game may ▲ Audience Chamber, and you may add 1 to your destiny draws in battle anywhere. Immune to Sabotage."},
            new String[]{"1283_25", "2283_25", "Preview", "2012-12-26", "2013-03-28", "Light: [Virtual Block 8] Scoundrels are smugglers. May use 1 Force ▼ Mos Eisely. Immune to Revolution. Dark: You lose no Force to Force drains at opponent's Kessel system. May not be converted."},
            new String[]{"1220_111", "2220_1111", "PC card image", "2013-02-25", "2013-04-27", "Deploy on your battleground. Once per battle, if opponent's card is hit by a non-[Permanent Weapon] weapon, opponent's total power is -4 (-2 if hit by a lightsaber)."});

    /** slip id, title, side, destiny of the Effect it is placed on, id that the older shield list plays as, game text */
    private static final String[][] SHIELD_SLIPS = {
            {"1200_19", "Allegations Of Corruption", "DARK", "5", "1100_9", "Plays on table. Once per game, may use 1 Force to stack one Interrupt just played here. To play any new Interrupt of the same name, player must first stack it here and use +1 Force for each Interrupt in stack, even if Interrupt is normally free."},
            {"1200_20", "Battle Order", "DARK", "5", "1100_10", "Plays on table. Unless Battle Plan on table, for either player to initiate a Force drain, that player must first use 3 Force unless that player occupies a battleground site and a battleground system."},
            {"1200_21", "Come Here You Big Coward", "DARK", "4", "1100_11", "Plays on table. While you occupy a battleground and opponent occupies less than two battlegrounds, cancel: Asteroid Sanctuary, opponent's Force drains at non-battleground locations, and opponent's Force retrieval."},
            {"1200_22", "Oppressive Enforcement", "DARK", "4", "1100_15", "Plays on table. Your Immediate Effects may play for free. Whenever opponent cancels your card with Sense or Alter, place that canceled card in Used Pile."},
            {"1200_23", "Resistance", "DARK", "4", "1116_63", "Plays on table. While you occupy at least three battlegrounds or opponent occupies no battlegrounds, you lose no more than 2 Force from each Force drain or 'insert' card."},
            {"1200_24", "Secret Plans", "DARK", "4", "1100_16", "Plays on table. If opponent is about to retrieve X Force, opponent must first use X Force or that retrieval is canceled. (X is equal to the full amount of Force allowed to be retrieved, regardless of the number of cards in opponent's Lost Pile.)"},
            {"1200_25", "There Is No Try", "DARK", "4", "1100_17", "Plays on table. Sense and Alter are now Lost Interrupts. When any player makes a destiny draw for Sense or Alter, and that destiny draw is successful, that player loses 2 Force."},
            {"1200_26", "A Tragedy Has Occurred", "LIGHT", "5", "1100_1", "Plays on table. Once per game, may use 1 Force to stack one Interrupt just played here. To play any new Interrupt of the same name, player must first stack it here and use +1 Force for each Interrupt in stack, even if Interrupt is normally free."},
            {"1200_27", "Aim High", "LIGHT", "3", "1100_2", "Plays on table. Whenever opponent retrieves X cards, opponent must first use X Force or that retrieval is canceled. (X is equal to the full amount of Force allowed to be retrieved, regardless of the number of cards in opponent's Lost Pile.)"},
            {"1200_28", "Battle Plan", "LIGHT", "5", "1100_3", "Plays on table. For either player to initiate a Force drain, that player must first use 3 Force unless that player occupies a battleground site and a battleground system."},
            {"1200_29", "Do, Or Do Not", "LIGHT", "4", "1100_4", "Plays on table. Sense and Alter are now Lost Interrupts. When any player makes a destiny draw for Sense or Alter, and that destiny draw is successful, that player loses 2 Force."},
            {"1200_30", "Wise Advice", "LIGHT", "4", "1100_7", "Plays on table. Your Immediate Effects may plays for free. Whenever opponent cancels your card with Sense or Alter, place that canceled card in Used Pile."},
    };

    private static SwccgCardBlueprintLibrary library;
    private static SwccgoFormatLibrary formats;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
        formats = new SwccgoFormatLibrary(library);
    }

    private static SwccgCardBlueprint card(String id) {
        return library.getSwccgoCardBlueprint(id);
    }

    private static boolean isLegal(String format, String id) {
        try {
            formats.getFormat(format).validateCard(id, false);
            return true;
        } catch (DeckInvalidException notLegal) {
            return false;
        }
    }

    @Test
    public void VersionsAreTheSameCardWithTheirOwnTextAndDates() {
        for (String[] v : VERSIONS)
            LegacyVersionAsserts.assertVersionOf(card(v[0]), card(v[1]), v[5], v[0], v[2], LocalDate.parse(v[3]), LocalDate.parse(v[4]));
    }

    @Test
    public void MarquandInBlizzard6PreviewLoreDoesNotSayEnclosed() {
        SwccgCardBlueprint preview = card("2261_59");
        assertEquals("Preview", preview.getLegacyVersion().label());
        assertEquals(LocalDate.of(2009, 5, 30), preview.getLegacyVersion().printedOn());
        assertEquals(card("1261_59").getGameText(), preview.getGameText());
        assertFalse(preview.getLore().contains("Enclosed"));
        assertFalse(preview.hasKeyword(Keyword.ENCLOSED));
        assertTrue(preview.hasKeyword(Keyword.DEATH_SQUADRON));
        assertTrue(card("1261_59").getLore().endsWith("Enclosed."));
        assertTrue(card("1261_59").hasKeyword(Keyword.ENCLOSED));
    }

    @Test
    public void TatooineCantinaVPreviewHasItsTextOnBothSides() {
        assertEquals("[Virtual Block 8] Scoundrels are smugglers. May use 1 Force ▼ Mos Eisely. Immune to Revolution.", card("2283_25").getLocationLightSideGameText());
        assertEquals(card("1283_25").getLocationDarkSideGameText(), card("2283_25").getLocationDarkSideGameText());
    }

    @Test
    public void VirtualShieldsSlipsCarryTheirPrintedWordsAndTheDestinyOfTheirEffect() {
        for (String[] s : SHIELD_SLIPS) {
            SwccgCardBlueprint slip = card(s[0]);
            assertNotNull(s[0], slip);
            assertEquals(s[1], slip.getTitle());
            assertTrue(s[1], slip.hasVirtualSuffix());
            assertEquals(s[1], Side.valueOf(s[2]), slip.getSide());
            assertEquals(s[1], Float.parseFloat(s[3]), slip.getDestiny(), 0.001f);
            assertEquals(s[1], s[5], slip.getGameText());
            // These two are placed on an Effect whose title prints no dot
            assertEquals(s[1], s[1].startsWith("Do, Or") || s[1].startsWith("Come Here") ? Uniqueness.UNRESTRICTED : Uniqueness.UNIQUE, slip.getUniqueness());
            assertEquals(s[1], ExpansionSet.VIRTUAL_SHIELDS, slip.getExpansionSet());
            assertEquals(s[1], 1, slip.getIconCount(Icon.LEGACY_BLOCK_D));
            assertEquals(s[1], 1, slip.getIconCount(Icon.DEFENSIVE_SHIELD));
            assertEquals(s[1], s[1].startsWith("Allegations") || s[1].startsWith("A Tragedy") ? 1 : 0, slip.getIconCount(Icon.GRABBER));
            assertTrue(s[1], slip.isLegacy());
            assertNull(s[1], slip.getLegacyVersion());
            assertTrue(s[1], isLegal("legacy", s[0]));
            // The Original Virtual shield it extends keeps its own set
            assertNotEquals(ExpansionSet.VIRTUAL_SHIELDS, card(s[4]).getExpansionSet());
            assertFalse(s[1], card(s[4]).isLegacy());
            // The PC shield list of 2007-2009
            String list = s[0].replace("1200_", "2200_");
            assertEquals(s[4], library.getBaseBlueprintId(list));
            assertTrue(list, isLegal("anything_goes", list));
            assertFalse(list, isLegal("legacy", list));
        }
    }

    @Test
    public void UltimatumVWasOnlyOnTheShieldList() {
        assertEquals("1116_38", library.getBaseBlueprintId("2200_31"));
        assertTrue(isLegal("anything_goes", "2200_31"));
        assertFalse(isLegal("legacy", "2200_31"));
        assertNull(card("1200_31"));
    }

    /** current id, older id, destiny on the PC card image, whether that image prints the dot */
    @Test
    public void ShieldsHaveTheStatsOfTheirSlipAndOfTheirCardImage() {
        for (Object[] s : new Object[][]{{"1200_2", "2200_2", 5f, false}, {"1200_4", "2200_4", 3f, false},
                {"1200_12", "2200_12", 3f, false}, {"1200_13", "2200_13", 3f, true}}) {
            SwccgCardBlueprint slip = card((String) s[0]);
            SwccgCardBlueprint image = card((String) s[1]);
            assertEquals(slip.getTitle(), 0, slip.getDestiny(), 0.001f);
            assertEquals(slip.getTitle(), Uniqueness.UNIQUE, slip.getUniqueness());
            assertEquals(slip.getTitle(), (Float) s[2], image.getDestiny(), 0.001f);
            assertEquals(slip.getTitle(), (Boolean) s[3] ? Uniqueness.UNIQUE : Uniqueness.UNRESTRICTED, image.getUniqueness());
            assertEquals(slip.getGameText(), image.getGameText());
            assertEquals(s[0], image.getLegacyVersion().currentPrintingId());
            assertTrue(isLegal("legacy", (String) s[0]));
            assertFalse(isLegal("legacy", (String) s[1]));
        }
    }

    @Test
    public void AbyssVBothVersionsAreUnique() {
        assertEquals(Uniqueness.UNIQUE, card("1200_15").getUniqueness());
        assertEquals(Uniqueness.UNIQUE, card("2200_15").getUniqueness());
    }

    @Test
    public void ConferenceRoomVPrintsTheLaserGateSentenceOnTheLightSide() {
        SwccgCardBlueprint room = card("1240_51");
        assertEquals("While opponent has total influence > 5 here, your Sense and Alter destiny draws are +2. [Virtual Block 4] Laser Gate is Immune to Sabotage.", room.getLocationLightSideGameText());
        assertFalse(room.getLocationDarkSideGameText().contains("Laser Gate"));
    }

    @Test
    public void OriginalPrintingsOfICantBelieveHesGoneAndTheCampHaveTheirOwnCards() {
        for (String[] s : new String[][]{{"2210_127", "1210_127", "2009-12-07"}, {"2272_26", "1272_26", "2010-12-15"}}) {
            LegacyVersion original = card(s[0]).getLegacyVersion();
            assertEquals(s[0], library.getBaseBlueprintId(s[0]));
            assertEquals(s[1], original.currentPrintingId());
            assertEquals("", original.label());
            assertEquals(LocalDate.parse(s[2]), original.printedOn());
        }
    }

    /** Every alias for a PC card image is an id of the same card, plays as a class that has its words, and is no extra card in the deck builder. */
    @Test
    public void PcCardImageIdsPlayAsACodedVersionOfTheSameCard() throws IOException {
        List<String> lines = new String(SwccgCardBlueprintLibrary.class.getResourceAsStream("/blueprintMapping.txt").readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        int start = 0;
        while (!lines.get(start).startsWith("# PC card images of Virtual Blocks 1-4"))
            start++;
        List<String> pool = LegacyCardPool.implementedVersionIds(library);
        int fronts = 0;
        for (String line : lines.subList(start + 1, lines.size())) {
            if (line.startsWith("#"))
                break;
            String id = line.split(",")[0];
            String target = line.split(",")[1];
            String currentId = LegacyVersion.currentPrintingIdOf(id);
            assertNotNull(id, currentId);
            SwccgCardBlueprint current = card(currentId);
            SwccgCardBlueprint played = card(id);
            assertNotNull(id, played);
            assertEquals(id, target, library.getBaseBlueprintId(target)); // a class, not another alias
            assertEquals(id, current.getTitle(), played.getTitle());
            assertEquals(id, current.getSide(), played.getSide());
            if (id.endsWith("_BACK"))
                continue;
            fronts++;
            boolean playsAsCurrent = target.equals(library.getBaseBlueprintId(currentId));
            if (!playsAsCurrent)
                assertEquals(id, currentId, played.getLegacyVersion().currentPrintingId());
            assertFalse(id, pool.contains(id));
            assertTrue(id, isLegal("anything_goes", id));
        }
        assertEquals(432, fronts);
    }
}
