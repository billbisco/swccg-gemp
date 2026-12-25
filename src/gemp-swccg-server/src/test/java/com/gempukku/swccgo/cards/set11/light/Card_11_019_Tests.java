package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.PlaceCardOutOfPlayFromLostPileEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** I Can't Believe He's Gone */
public class Card_11_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gone", "11_19");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("dannik", "2_84");
                    put("amanaman", "6_92");
                    put("martinet", "207_24");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ICantBelieveHesGoneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gone").getBlueprint();

        assertEquals("I Can't Believe He's Gone", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader, Tarkin and the given character battle Obi-Wan, who is forfeited; Dark Side may then use the character. */
    private VirtualTableScenario ObiWanForfeitedWith(String collector) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("gone"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard(collector));
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment();
        scn.LSChooseCard(scn.GetLSCard("obi"));
        return scn;
    }

    private boolean MayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(card);
    }

    @Test
    public void ICantBelieveHesGoneMayDeployWhenJustLostObiWanIsPlacedOutOfPlay() {
        for (String collector : new String[]{"dannik", "amanaman", "martinet"}) {
            var scn = ObiWanForfeitedWith(collector);
            var gone = scn.GetLSCard("gone");
            scn.DSUseCardAction(scn.GetDSCard(collector));
            if (collector.equals("martinet")) {
                //Light Side does not lose Force instead
                scn.PassAllResponsesUntil("Do you want to lose 2 Force instead");
                scn.LSChooseNo();
            }
            for (int i = 0; i < 20 && !MayPlay(scn, gone); i++) {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
            scn.LSPlayCard(gone);
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, gone);
        }
    }

    @Test
    public void ICantBelieveHesGoneMayDeployWhenObiWanIsPlacedOutOfPlayFromLostPile() {
        var scn = GetScenario();
        var gone = scn.GetLSCard("gone");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        scn.MoveCardsToLSHand(gone);
        scn.MoveCardsToTopOfLSLostPile(obi);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.DSExecuteAdHocEffect(vader, new PlaceCardOutOfPlayFromLostPileEffect(new TopLevelGameTextAction(vader, scn.DS, vader.getCardId()), scn.DS, scn.LS, obi, false));
        scn.DSChooseCard(obi);
        for (int i = 0; i < 20 && !MayPlay(scn, gone); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.OUT_OF_PLAY, obi);
        scn.LSPlayCard(gone);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, gone);
    }
}
