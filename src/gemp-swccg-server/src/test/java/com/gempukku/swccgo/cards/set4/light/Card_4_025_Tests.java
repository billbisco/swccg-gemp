package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Hiding In The Garbage */
public class Card_4_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_25"); // Hiding In The Garbage
                    put("nightfall", "1_56"); // Nightfall
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HidingInTheGarbageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hiding In The Garbage", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HidingInTheGarbageUsesTwoForceToDeployOnYourSideOfTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(VirtualTableScenario.LS, scn.GetLSCard("card").getZoneOwner());
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario GetDeclared(String type) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("nightfall"), scn.GetLSCard("trooper2"), scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChoose(type);
        for (int i = 0; i < 20 && !scn.AwaitingDSControlPhaseActions(); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void HidingInTheGarbageUsesForceOneByOneUntilCardOfDeclaredTypeIsRevealedAndTakenIntoHand() {
        var scn = GetDeclared("Effect");
        assertInHand(scn.GetLSCard("nightfall"));
        assertEquals(2, scn.GetLSUsedPileCount());
        assertTrue(scn.GetLSForcePileCount() > 0);
    }

    @Test
    public void HidingInTheGarbageDepletesForcePileIfNoCardOfDeclaredTypeIsRevealed() {
        var scn = GetDeclared("Vehicle");
        assertEquals(0, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetLSHandCount());
    }
}
