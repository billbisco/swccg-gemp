package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_2_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("recharging", "2_31");
                    put("kessel", "1_126");
                    put("endor", "8_68");
                }},
                new HashMap<>() {{
                    put("deathStar", "2_143");
                    put("laser", "2_161");
                    put("laser2", "9_182");
                    put("deathStar2", "9_142");
                    put("ignition", "2_130");
                }},
                10,
                10,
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
    public void CommenceRechargingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("recharging").getBlueprint();

        assertEquals("Commence Recharging", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CommenceRechargingStopsPlanetsBeingFiredAtUntilEightCardsAreStacked() {
        var scn = GetScenario();
        var recharging = scn.GetLSCard("recharging");
        var kessel = scn.GetLSCard("kessel");
        var deathStar = scn.GetDSCard("deathStar");
        var laser = scn.GetDSCard("laser");
        var ignition = scn.GetDSCard("ignition");

        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(kessel);
        scn.AttachCardsTo(deathStar, laser);
        deathStar.setSystemOrbited(Title.Kessel);
        scn.MoveCardsToDSHand(ignition);
        scn.MoveCardsToLSHand(recharging);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(recharging);
        scn.LSChooseCard(laser);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(laser, recharging));

        scn.StackCardsFaceDownOn(recharging, scn.GetDSFillerRange(6).toArray(new PhysicalCardImpl[0]));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertFalse(scn.DSCardPlayAvailable(ignition));
        var top = scn.GetTopOfDSForcePile();
        scn.DSUseCardAction(recharging, "Stack top card of Force Pile");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(recharging, top));
        assertEquals(7, scn.GetStackedCards(recharging).size());
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(ignition));
        scn.DSUseCardAction(recharging, "Stack top card of Force Pile");
        scn.PassAllResponses();
        scn.LSPass();
        assertEquals(8, scn.GetStackedCards(recharging).size());
        assertFalse(scn.DSCardActionAvailable(recharging, "Stack top card of Force Pile"));
        assertTrue(scn.DSCardPlayAvailable(ignition));
    }

    @Test
    public void CommenceRechargingIsCanceledWhenSuperlaserFiresAndStackedCardsGoToUsedPile() {
        var scn = GetScenario();
        var recharging = scn.GetLSCard("recharging");
        var kessel = scn.GetLSCard("kessel");
        var deathStar = scn.GetDSCard("deathStar");
        var laser = scn.GetDSCard("laser");
        var ignition = scn.GetDSCard("ignition");

        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(kessel);
        scn.AttachCardsTo(deathStar, laser);
        scn.AttachCardsTo(laser, recharging);
        deathStar.setSystemOrbited(Title.Kessel);
        scn.StackCardsFaceDownOn(recharging, scn.GetDSFillerRange(8).toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToDSHand(ignition);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        int used = scn.GetDSUsedPileCount();
        scn.DSPlayCard(ignition);
        scn.PassAllResponses();
        scn.DSChooseOption("Default order");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, recharging);
        assertTrue(scn.GetDSUsedPileCount() >= used + 8);
        assertFalse(kessel.isBlownAway());
    }

    @Test
    public void CommenceRechargingOnTheSuperlaserMarkTwoDoesNotStopTheOtherSuperlaser() {
        var scn = GetScenario();
        var recharging = scn.GetLSCard("recharging");
        var kessel = scn.GetLSCard("kessel");
        var endor = scn.GetLSCard("endor");
        var deathStar = scn.GetDSCard("deathStar");
        var laser = scn.GetDSCard("laser");
        var laser2 = scn.GetDSCard("laser2");
        var deathStar2 = scn.GetDSCard("deathStar2");
        var ignition = scn.GetDSCard("ignition");

        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(deathStar2);
        scn.MoveLocationToTable(kessel);
        scn.AttachCardsTo(deathStar, laser);
        scn.AttachCardsTo(deathStar2, laser2);
        scn.AttachCardsTo(laser2, recharging);
        deathStar.setSystemOrbited(Title.Kessel);
        scn.MoveCardsToDSHand(ignition);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(ignition));
    }
}
