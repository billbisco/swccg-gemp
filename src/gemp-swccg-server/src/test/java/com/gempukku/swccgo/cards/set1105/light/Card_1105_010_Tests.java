package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1105_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("maneuver", "1105_10");
                    put("lukeSaber", "9_90");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("boba", "108_5");
                    put("vaderSaber", "1_324");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                Shields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void IneffectiveManeuverStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("maneuver").getBlueprint();

        assertEquals("Ineffective Maneuver", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    static final StartingSetup Shields = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("s1", "13_15");
                put("s2", "13_16");
                put("s3", "13_30");
                put("s4", "13_6");
                put("s5", "13_35");
                put("s6", "13_4");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("to stack");
            assertEquals(5, scn.LSGetChoiceMin());
            assertEquals(5, scn.LSGetChoiceMax());
            scn.LSChooseCards(scn.GetLSCard("s1"), scn.GetLSCard("s2"), scn.GetLSCard("s3"), scn.GetLSCard("s4"), scn.GetLSCard("s5"));
        }
    };

    @Test
    public void IneffectiveManeuverStacksExactlyFiveCardsFromOutsideDeckFaceDown() {
        var scn = GetScenario();
        scn.StartGame();
        var maneuver = scn.GetLSCard("maneuver");
        assertInZone(Zone.SIDE_OF_TABLE, maneuver);
        assertEquals(5, scn.GetStackedCards(maneuver).size());
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetLSCard("s1"));
        assertInZone(Zone.OUTSIDE_OF_DECK, scn.GetLSCard("s6"));
    }

    @Test
    public void IneffectiveManeuverPlaysThreeDefensiveShieldsPerGame() {
        var scn = GetScenario();
        scn.StartGame();
        var maneuver = scn.GetLSCard("maneuver");
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String shield : new String[]{"s1", "s2", "s3"}) {
            scn.LSUseCardAction(maneuver, "Play a Defensive Shield");
            scn.LSChooseCard(scn.GetLSCard(shield));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(shield));
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(maneuver));
        assertEquals(2, scn.GetStackedCards(maneuver).size());
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(maneuver));
    }

    private void HitLuke(boolean permanentWeapon, int forfeit) {
        var scn = GetScenario();
        scn.StartGame();
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();
        var shooter = scn.GetDSCard(permanentWeapon ? "boba" : "vader");
        scn.MoveCardsToLocation(site, luke, shooter);
        if (!permanentWeapon)
            scn.AttachCardsTo(shooter, scn.GetDSCard("vaderSaber"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(permanentWeapon ? shooter : scn.GetDSCard("vaderSaber"), "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertEquals(forfeit, scn.GetForfeit(luke));
    }

    @Test
    public void IneffectiveManeuverMakesCharacterHitByPermanentWeaponPrintedForfeitMinusThree() {
        HitLuke(true, 4);
    }

    @Test
    public void IneffectiveManeuverDoesNotProtectFromLightsaberCard() {
        HitLuke(false, 0);
    }
}
