package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

public class Card_601_181_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "12_13");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("dooku", "601_181");
                    put("sidious", "14_78");
                    put("lightning", "15_241");
                    put("push", "200_120");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void CountDookuStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dooku").getBlueprint();

        assertEquals("Count Dooku", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.PILOT);
            add(Icon.SEPARATIST);
            add(Icon.EPISODE_I);
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.LEGACY_BLOCK_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int DeployCost(boolean sidiousOnTable) {
        var scn = GetScenario();
        var dooku = scn.GetDSCard("dooku");
        var sidious = scn.GetDSCard("sidious");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (sidiousOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), sidious);
        scn.MoveCardsToDSHand(dooku);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(dooku, site);
        assertAtLocation(site, dooku);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CountDookuDeploysForOneLessWithSidiousOnTable() {
        assertEquals(6, DeployCost(false));
        assertEquals(5, DeployCost(true));
    }

    @Test
    public void CountDookuGainsPowerAndImmunityWithJediHere() {
        var scn = GetScenario();
        var dooku = scn.GetDSCard("dooku");
        var obi = scn.GetLSCard("obi");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, dooku);
        assertEquals(5, scn.GetPower(dooku));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dooku), scn.epsilon);
        scn.MoveCardsToLocation(site, obi);
        assertEquals(6, scn.GetPower(dooku));
        assertEquals(8, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), dooku), scn.epsilon);
    }

    @Test
    public void CountDookuTakesForceLightningOrForcePushIntoHandWhenOpponentInitiatesBattleHere() {
        var scn = GetScenario();
        var dooku = scn.GetDSCard("dooku");
        var lightning = scn.GetDSCard("lightning");
        var push = scn.GetDSCard("push");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, dooku, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(lightning, push, vader);
        scn.LSInitiateBattle(site);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(dooku, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(push);
        scn.PassAllResponses();
        assertInHand(push);
    }
}
