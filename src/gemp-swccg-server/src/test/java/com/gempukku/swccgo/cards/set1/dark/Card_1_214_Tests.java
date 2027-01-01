package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_214_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("rifle", "1_153");
                    put("rifle2", "1_153");
                    put("rifle3", "1_153");
                    put("alter", "1_70");
                }},
                new HashMap<>() {{
                    put("card", "1_214");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                }},
                60, 60,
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
    public void DisarmedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Disarmed", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DISARMING_CARD);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    private void setUp(VirtualTableScenario scn) {
        var lsite = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetLSCard("rifle");
        var rifle2 = scn.GetLSCard("rifle2");
        var card = scn.GetDSCard("card");
        var rifle3 = scn.GetLSCard("rifle3");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, luke, rebel, trooper);
        scn.AttachCardsTo(luke, rifle, rifle2);
        scn.MoveCardsToDSHand(card);
        scn.MoveCardsToLSHand(rifle3);
    }

    @Test
    public void DisarmedDisarmsArmedOpponentsCharacterAndKeepsItFromCarryingWeapons() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var card = scn.GetDSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var rifle2 = scn.GetLSCard("rifle2");
        var rifle3 = scn.GetLSCard("rifle3");

        setUp(scn);
        scn.AttachCardsTo(trooper, blaster);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(card);
        assertFalse(scn.DSHasCardChoiceAvailable(rebel));
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, card));
        assertInZone(Zone.LOST_PILE, rifle, rifle2);
        assertEquals(2, scn.GetPower(luke));
        assertTrue(scn.IsAttachedTo(trooper, blaster));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rifle3);
        assertTrue(scn.LSHasCardChoiceAvailable(rebel));
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
    }

    @Test
    public void DisarmedNotPlayableUnlessYouAlsoHaveACharacterWithAWeaponThere() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        setUp(scn);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(card));
    }

    @Test
    public void DisarmedNotPlayableInDeployPhaseButPlayableInOpponentsControlPhase() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");

        setUp(scn);
        scn.AttachCardsTo(trooper, blaster);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSPlayCardAndPassResponses(card, luke);
        assertTrue(scn.IsAttachedTo(luke, card));
    }
}
