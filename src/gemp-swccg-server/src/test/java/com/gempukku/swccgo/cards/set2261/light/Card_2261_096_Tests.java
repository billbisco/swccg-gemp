package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertTrue;

/** I've Decided To Go Back (V) original version of 1261_96. */
public class Card_2261_096_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("back", "2261_96");
                    put("panaka", "12_2"); // Captain Panaka
                    put("vpadme", "1111_13"); // Padme Naberrie (V), Original Virtual printing
                    put("ric", "12_24");
                    put("amidala", "14_25"); // Queen Amidala
                    put("vamidala", "1250_52"); // Senator Padme Amidala (V)
                    put("leia", "1_17"); // ability 3
                    put("luke", "1_19"); // ability 4
                    put("trooper", "1_28");
                    put("senate", "12_75");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("sense", "1_267");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void IveDecidedToGoBackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("back").getBlueprint();

        assertEquals("I've Decided To Go Back", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String DEPLOY = "Deploy a card";
    private static final String RETRIEVE = "Retrieve a card";
    private static final String DEFEND = "Make character power +2";

    private VirtualTableScenario InHand(boolean lost, String... cards) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("back"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        for (String card : cards) {
            if (lost)
                scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard(card));
            else
                scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(card));
        }
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void IveDecidedToGoBackDeploysPanakaRicOlieOrNonVirtualAmidalaFromReserveDeck() {
        for (String card : new String[]{"panaka", "ric", "amidala"}) {
            var scn = InHand(false, "panaka", "ric", "amidala", "vamidala", "vpadme", "leia");
            scn.LSPlayCard(scn.GetLSCard("back"), DEPLOY);
            scn.PassAllResponses();
            assertEquals(3, scn.LSGetSelectableCount());
            scn.LSChooseCard(scn.GetLSCard(card));
            scn.LSChooseCard(scn.GetLSStartingLocation());
            scn.PassAllResponses();
            assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard(card));
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("back"));
        }
    }

    @Test
    public void IveDecidedToGoBackUsesOneForceToRetrieveOneOfThem() {
        var scn = InHand(true, "panaka", "vpadme", "vamidala", "amidala", "leia");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("back"), RETRIEVE);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("amidala"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("amidala"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("panaka"), scn.GetLSCard("vpadme"), scn.GetLSCard("vamidala"));
    }

    private VirtualTableScenario Defending(String location, String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        var site = location.equals("senate") ? scn.GetLSCard("senate") : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("back"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        return scn;
    }

    @Test
    public void IveDecidedToGoBackHelpsAnAbilityThreeCharacterDefendingAlone() {
        var scn = Defending("site", "leia");
        int power = scn.GetPower(scn.GetLSCard("leia"));
        scn.LSPlayCard(scn.GetLSCard("back"), DEFEND);
        scn.PassAllResponses();
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("leia")));
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
        assertEquals(1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, true));
    }

    @Test
    public void IveDecidedToGoBackDoesNotHelpAbilityFourOrACharacterWhoIsNotAlone() {
        var scn = Defending("site", "luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("back"), DEFEND));
        scn = Defending("site", "leia", "trooper");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("back"), DEFEND));
    }

    @Test
    public void IveDecidedToGoBackDoesNotHelpAtSenate() {
        var scn = Defending("senate", "leia");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("back"), DEFEND));
    }

    @Test
    public void IveDecidedToGoBackDoesNotHelpTheAttacker() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("back"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("back"), DEFEND));
    }

    @Test
    public void IveDecidedToGoBackIsImmuneToSense() {
        var scn = Defending("site", "leia");
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.LSPlayCard(scn.GetLSCard("back"), DEFEND);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_96", "current", "1261_96")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IveDecidedToGoBackIdentityAndVersionInfo() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_96", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "Use 1 Force to ▼ (or retrieve) Panaka, Ric Olie, or non-[Virtual] Amidala. OR If your ability = 3 character defending a battle alone at a site (except Senate), character is power +2, adds one destiny to power, and may draw one battle destiny if unable to otherwise. (Immune to Sense.)");
    }
}
