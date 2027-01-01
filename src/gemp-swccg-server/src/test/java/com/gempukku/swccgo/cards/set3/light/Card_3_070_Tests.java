package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tauntaun", "3_70");
                    put("luke", "1_19");
                    put("trench", "3_63");
                    put("ridge", "3_62");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("exposure", "3_124");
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
    public void TauntaunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tauntaun").getBlueprint();

        assertEquals("Tauntaun", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CREATURE, card.getCardSubtype());
        assertEquals(0.25, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("tauntaun")), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TAUNTAUN);
        }});
    }

    @Test
    public void TauntaunDeploysOnlyOnHothAndCarriesOneRider() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveCardsToLSHand(scn.GetLSCard("tauntaun"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("tauntaun"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("trench"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("trench"), scn.GetLSCard("tauntaun"));
        assertEquals(1, scn.GetPassengerCapacity(scn.GetLSCard("tauntaun")));
    }

    /** The Tauntaun with Luke riding is at the Snow Trench with a Stormtrooper. */
    private VirtualTableScenario Riding(boolean opponent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("tauntaun"));
        scn.BoardAsPassenger(scn.GetLSCard("tauntaun"), scn.GetLSCard("luke"));
        if (opponent)
            scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("tk"));
        return scn;
    }

    @Test
    public void TauntaunMayMoveAsReactFromBattle() {
        var scn = Riding(true);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("trench"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("tauntaun"), "react");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("ridge")))
            scn.LSChooseCard(scn.GetLSCard("ridge"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("ridge"), scn.GetLSCard("tauntaun"));
    }

    @Test
    public void TauntaunMayBeSacrificedToMakeRiderImmuneToExposureThisTurn() {
        var scn = Riding(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Exposure));
        scn.LSUseCardAction(scn.GetLSCard("tauntaun"), "Sacrifice");
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("luke"), "Jump off");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("tauntaun"));
        assertAtLocation(scn.GetLSCard("trench"), scn.GetLSCard("luke"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Exposure));
        scn.SkipToDSTurn();
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Exposure));
    }
}
