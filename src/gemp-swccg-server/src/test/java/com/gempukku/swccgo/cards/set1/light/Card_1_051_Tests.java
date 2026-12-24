package com.gempukku.swccgo.cards.set1.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jawa", "1_12");
                    put("trooper", "1_28");
                    put("siesta", "1_51");
                }},
                new HashMap<>() {{
                    put("ds_jawa", "1_182");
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
    public void JawaSiestaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("siesta").getBlueprint();

        assertEquals("Jawa Siesta", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void JawaSiestaUsesThreeForceFromBothPlayersAndAddsOneToForfeitOfYourJawas() {
        var scn = GetScenario();
        var jawa = scn.GetLSCard("jawa");
        var trooper = scn.GetLSCard("trooper");
        var siesta = scn.GetLSCard("siesta");
        var ds_jawa = scn.GetDSCard("ds_jawa");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, jawa, trooper, ds_jawa);
        scn.MoveCardsToLSHand(siesta);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        int dsForce = scn.GetDSForcePileCount();
        int lsForce = scn.GetLSForcePileCount();
        assertEquals(1, Forfeit(scn, jawa), scn.epsilon);

        //test1: 3 Force from each player's Force Pile
        scn.LSDeployCard(siesta);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, siesta);
        assertEquals(lsForce - 3, scn.GetLSForcePileCount()); //test1
        assertEquals(dsForce - 3, scn.GetDSForcePileCount()); //test1

        //test2: your Jawa is forfeit +1; other cards and the opponent's Jawa are not
        assertEquals(2, Forfeit(scn, jawa), scn.epsilon); //test2
        assertEquals(2, Forfeit(scn, trooper), scn.epsilon); //test2
        assertEquals(1, Forfeit(scn, ds_jawa), scn.epsilon); //test2
    }

    @Test
    public void JawaSiestaMayNotDeployIfOpponentHasLessThanThreeForce() {
        var scn = GetScenario();
        var siesta = scn.GetLSCard("siesta");

        scn.StartGame();
        scn.MoveCardsToLSHand(siesta);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(siesta));
    }

    @Test
    public void JawaSiestaMayNotDeployIfYouHaveLessThanThreeForce() {
        var scn = GetScenario();
        var siesta = scn.GetLSCard("siesta");

        scn.StartGame();
        scn.MoveCardsToLSHand(siesta);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.LSActivateForceCheat(4);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(siesta));
    }
}
