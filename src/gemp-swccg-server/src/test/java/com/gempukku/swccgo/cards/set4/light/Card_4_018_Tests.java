package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_18");
                    put("field", "4_81");
                    put("field2", "4_81");
                    put("kessel", "1_126");
                    put("corvette", "1_140");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("isd", "1_302");
                    put("other", "1_302");
                    put("vader", "1_168");
                    put("tie", "1_304");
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
    public void AsteroidsDoNotConcernMeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Asteroids Do Not Concern Me", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void target(VirtualTableScenario scn, PhysicalCardImpl isdLocation) {
        var kessel = scn.GetLSCard("kessel");
        var field = scn.GetLSCard("field");
        var field2 = scn.GetLSCard("field2");
        var card = scn.GetLSCard("card");
        var isd = scn.GetDSCard("isd");
        var tie = scn.GetDSCard("tie");
        var other = scn.GetDSCard("other");
        var corvette = scn.GetLSCard("corvette");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveLocationToTable(field2);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(isdLocation, isd, tie, other);
        scn.MoveCardsToLocation(kessel, corvette);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.LSChooseCard(field);
        assertFalse(scn.LSHasCardChoiceAvailable(tie));
        assertFalse(scn.LSHasCardChoiceAvailable(corvette));
        scn.LSChooseCard(isd);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(field, card));
    }

    @Test
    public void AsteroidsDoNotConcernMePilotsAboardTargetMayNotUseAbilityForBattleDestiny() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var isd = scn.GetDSCard("isd");
        var vader = scn.GetDSCard("vader");
        var other = scn.GetDSCard("other");
        var tie = scn.GetDSCard("tie");

        target(scn, kessel);
        scn.BoardAsPilot(isd, vader);
        scn.MoveCardsToDSHand(other);
        scn.MoveCardsToDSHand(tie);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(kessel);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        assertFalse(scn.DSDecisionAvailable("battle destiny?"));
    }

    @Test
    public void AsteroidsDoNotConcernMePilotsAboardAnUntargetedStarshipMayUseAbilityForBattleDestiny() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var other = scn.GetDSCard("other");
        var vader = scn.GetDSCard("vader");

        target(scn, kessel);
        scn.BoardAsPilot(other, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(kessel);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        assertTrue(scn.DSDecisionAvailable("battle destiny?"));
    }

    private void drawAsteroidDestiny(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var field2 = scn.GetLSCard("field2");
        target(scn, field2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(starship, "asteroid");
        scn.PassAllResponses();
    }

    @Test
    public void AsteroidsDoNotConcernMeSubtractsFourFromAsteroidDestinyAgainstTarget() {
        var scn = GetScenario();
        var isd = scn.GetDSCard("isd");
        var field2 = scn.GetLSCard("field2");

        drawAsteroidDestiny(scn, isd); //armor 6
        assertAtLocation(field2, isd);
    }

    @Test
    public void AsteroidsDoNotConcernMeDoesNotSubtractFromAsteroidDestinyAgainstAnotherStarship() {
        var scn = GetScenario();
        var other = scn.GetDSCard("other");

        drawAsteroidDestiny(scn, other);
        assertInZone(Zone.LOST_PILE, other);
    }

    @Test
    public void AsteroidsDoNotConcernMeCanceledWhenReachedByTarget() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var field2 = scn.GetLSCard("field2");
        var isd = scn.GetDSCard("isd");
        var field = scn.GetLSCard("field");
        var card = scn.GetLSCard("card");

        target(scn, kessel);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(field2, isd);
        assertTrue(scn.IsAttachedTo(field, card));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(isd, field);
        scn.PassAllResponses();
        assertAtLocation(field, isd);
        assertInZone(Zone.LOST_PILE, card);
    }
}
