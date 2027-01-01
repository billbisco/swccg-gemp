package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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
import static org.junit.Assert.assertTrue;

public class Card_13_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("colo", "13_11");
                    put("trooper", "1_28");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("sando", "13_85");
                    put("tarkin", "1_179");
                    put("stormtrooper", "1_194");
                    put("blaster", "1_317");
                }},
                10, 10,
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
    public void SandoAquaMonsterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sando").getBlueprint();

        assertEquals("Sando Aqua Monster", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Huge creature that is feline in nature and moves on its hind legs. Slow movement makes it difficult for the monster to feed, but whenever a confrontation arises it always wins.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    private VirtualTableScenario sandoOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("sando"));
        return scn;
    }

    @Test
    public void SandoAquaMonsterStacksDrawnDestinyOnlyWhileNoCardHere() {
        var scn = sandoOnTable();
        var sando = scn.GetDSCard("sando");
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        var drawn = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(sando, "Draw destiny and stack card");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(sando, drawn));
        assertFalse(drawn.isFlipped());

        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(sando));
    }

    /** Passes responses one player at a time until Dark Side is offered the action. */
    private void passUntilOffered(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        for(int i = 0; i < 20; ++i) {
            System.out.println("NOIF 0 "+(scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("optional responses") && scn.DSCardActionAvailable(card, text)));
            if(scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("optional responses") && scn.DSCardActionAvailable(card, text))
                return;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    private VirtualTableScenario battleUntilSubstituteOffered() {
        var scn = sandoOnTable();
        var site = scn.GetLSStartingLocation();
        scn.StackCardsOn(scn.GetDSCard("sando"), scn.GetDSDestiny(7));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.DSActivateForceCheat(3);
        scn.PrepareDSDestiny(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(2);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        passUntilOffered(scn, scn.GetDSCard("sando"), "Substitute destiny");
        return scn;
    }

    @Test
    public void SandoAquaMonsterCardHereIsUsedInsteadOfBattleDestinyThenLost() {
        var scn = battleUntilSubstituteOffered();
        scn.DSUseCardAction(scn.GetDSCard("sando"), "Substitute destiny");
        scn.PassResponses("REMOVED_FROM_STACKED");
        scn.PassDestinyDrawResponses();
        assertEquals(7, scn.GetDSTotalDestiny());
        assertInZone(Zone.LOST_PILE, scn.GetDSDestiny(7));
        assertEquals(0, scn.GetStackedCards(scn.GetDSCard("sando")).size());
    }

    @Test
    public void SandoAquaMonsterCardHereMayBeKeptWhenDrawingBattleDestiny() {
        var scn = battleUntilSubstituteOffered();
        scn.DSPass();
        scn.PassDestinyDrawResponses();
        assertEquals(2, scn.GetDSTotalDestiny());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("sando"), scn.GetDSDestiny(7)));
    }

    @Test
    public void SandoAquaMonsterCardHereIsUsedInsteadOfWeaponDestinyThenLost() {
        var scn = sandoOnTable();
        var site = scn.GetLSStartingLocation();
        var sando = scn.GetDSCard("sando");
        scn.StackCardsOn(sando, scn.GetDSDestiny(7));
        scn.MoveCardsToLocation(site, scn.GetDSCard("stormtrooper"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("blaster"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("blaster"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        passUntilOffered(scn, sando, "Substitute destiny");
        scn.DSUseCardAction(sando, "Substitute destiny");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("obi").isHit());
        assertInZone(Zone.LOST_PILE, scn.GetDSDestiny(7));
    }

    @Test
    public void SandoAquaMonsterCancelsColoClawFishBeingPlayed() {
        var scn = sandoOnTable();
        var colo = scn.GetLSCard("colo");
        scn.MoveCardsToLSHand(colo);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(colo);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, colo);
    }

    @Test
    public void SandoAquaMonsterCancelsColoClawFishOnTableWhenDeployed() {
        var scn = GetScenario();
        var colo = scn.GetLSCard("colo");
        var sando = scn.GetDSCard("sando");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(colo);
        scn.MoveCardsToDSHand(sando);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(sando);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, sando);
        assertInZone(Zone.LOST_PILE, colo);
    }
}
