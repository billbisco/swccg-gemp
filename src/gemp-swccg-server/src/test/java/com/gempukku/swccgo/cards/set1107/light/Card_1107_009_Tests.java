package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1107_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tantive", "1107_9");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("coruscant", "7_275");
                    put("kiffex", "2_147");
                    put("dantooine", "1_282");
                }},
                40, 40,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TantiveIVStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tantive").getBlueprint();

        assertEquals(Title.Tantive_IV, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.TANTIVE_IV);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private int addedIcons(VirtualTableScenario scn, Icon icon, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getIconCount(scn.gameState(), location, icon) - location.getBlueprint().getIconCount(icon);
    }


    @Test
    public void TantiveIVDeploysWithoutPresenceOrForceIcons() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        var coruscant = scn.GetDSCard("coruscant");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLSHand(tantive);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(tantive, coruscant);
        assertAtLocation(coruscant, tantive);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void TantiveIVPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        var kiffex = scn.GetDSCard("kiffex");

        scn.StartGame();
        scn.MoveLocationToTable(kiffex);
        scn.MoveCardsToLocation(kiffex, tantive);
        assertEquals(2, scn.GetLSAbilityAtLocation(kiffex));
    }

    @Test
    public void TantiveIVMayAddThreePilotsAndFourPassengers() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        assertEquals(3, tantive.getBlueprint().getPilotCapacity());
        assertEquals(4, tantive.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void TantiveIVAddsOneLightAndOneDarkForceIconAtDarkSideSystemOnly() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        var kiffex = scn.GetDSCard("kiffex");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(kiffex);
        scn.MoveLocationToTable(dantooine);
        assertEquals(0, addedIcons(scn, Icon.LIGHT_FORCE, kiffex));
        assertEquals(0, addedIcons(scn, Icon.DARK_FORCE, kiffex));

        scn.MoveCardsToLocation(kiffex, tantive);
        assertEquals(1, addedIcons(scn, Icon.LIGHT_FORCE, kiffex));
        assertEquals(1, addedIcons(scn, Icon.DARK_FORCE, kiffex));
        assertEquals(0, addedIcons(scn, Icon.LIGHT_FORCE, dantooine));
        assertEquals(0, addedIcons(scn, Icon.DARK_FORCE, dantooine));
    }

    @Test
    public void TantiveIVAddsNoForceIconsAtLightSideSystem() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        var tibrin = scn.GetLSCard("starting-location");

        scn.StartGame();
        scn.MoveCardsToLocation(tibrin, tantive);
        assertEquals(0, addedIcons(scn, Icon.LIGHT_FORCE, tibrin));
        assertEquals(0, addedIcons(scn, Icon.DARK_FORCE, tibrin));
    }

    @Test
    public void TantiveIVLetsOnlyItselfIgnoreTheForceIconRequirement() {
        var scn = GetScenario();
        var ywing = scn.GetLSCard("ywing");
        var tibrin = scn.GetLSCard("starting-location");
        var coruscant = scn.GetDSCard("coruscant");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLSHand(ywing);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(ywing);
        assertTrue(scn.LSHasCardChoiceAvailable(tibrin));
        assertFalse(scn.LSHasCardChoiceAvailable(coruscant));
    }
}
