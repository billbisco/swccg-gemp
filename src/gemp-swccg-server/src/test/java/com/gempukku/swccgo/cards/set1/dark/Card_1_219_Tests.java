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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_219_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ls_jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("jawa", "1_182");
                    put("trooper", "1_194");
                    put("pack", "1_219");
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
    public void JawaPackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pack").getBlueprint();

        assertEquals("Jawa Pack", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
    public void JawaPackUsesThreeForceFromBothPlayersAndAddsOneToForfeitOfYourJawas() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");
        var trooper = scn.GetDSCard("trooper");
        var pack = scn.GetDSCard("pack");
        var ls_jawa = scn.GetLSCard("ls_jawa");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, jawa, trooper, ls_jawa);
        scn.MoveCardsToDSHand(pack);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        int dsForce = scn.GetDSForcePileCount();
        int lsForce = scn.GetLSForcePileCount();
        assertEquals(1, Forfeit(scn, jawa), scn.epsilon);

        //test1: 3 Force from each player's Force Pile
        scn.DSDeployCard(pack);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, pack);
        assertEquals(dsForce - 3, scn.GetDSForcePileCount()); //test1
        assertEquals(lsForce - 3, scn.GetLSForcePileCount()); //test1

        //test2: your Jawa is forfeit +1; other cards and the opponent's Jawa are not
        assertEquals(2, Forfeit(scn, jawa), scn.epsilon); //test2
        assertEquals(2, Forfeit(scn, trooper), scn.epsilon); //test2
        assertEquals(1, Forfeit(scn, ls_jawa), scn.epsilon); //test2
    }

    @Test
    public void JawaPackMayNotDeployIfOpponentHasLessThanThreeForce() {
        var scn = GetScenario();
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        scn.MoveCardsToDSHand(pack);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(pack));
    }

    @Test
    public void JawaPackMayNotDeployIfYouHaveLessThanThreeForce() {
        var scn = GetScenario();
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        scn.MoveCardsToDSHand(pack);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(6);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(pack));
    }
}
