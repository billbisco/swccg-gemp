package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("effect", "211_29");
                    put("stardust", "209_18");
                    put("vault", "209_25");
                    put("beach", "209_24");
                    put("scarif", "209_23");
                    put("saw", "209_12");
                    put("spy", "3_26");
                    put("spy2", "2_5");
                    put("nonspy", "2_9");
                    put("cal", "3_2");
                    put("nightfall", "1_56");
                    put("naboo", "1_127");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("kenobi", "1_21");
                    put("gift", "1_82");
                }},
                new HashMap<>()
                {{
                    put("dstrooper", "1_194");
                    put("vader", "1_168");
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
    public void MakeTenMenFeelLikeAHundredStatsAndKeywordsAreCorrect() {
        /**
         * Title: Make Ten Men Feel Like A Hundred
         * Side: Light
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 5
         * Lore: Blank.
         * Game Text: If Stardust on table, deploy on table. Nightfall is canceled. Saw is a spy. Rebel spies deploy
         *              -1 to Scarif. Once per battle, if you just drew a Rebel spy for destiny, may retrieve 1
         *              Force. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Make Ten Men Feel Like A Hundred", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MakeTenMenFeelLikeAHundredDeploysOnlyWhileStardustIsOnTable() {
        var scn = GetScenario();

        var effect = scn.GetLSCard("effect");
        var stardust = scn.GetLSCard("stardust");
        var vault = scn.GetLSCard("vault");

        scn.StartGame();

        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(effect));
        scn.LSPass();
        scn.SkipToDSTurn();
        scn.MoveLocationToTable(vault);
        scn.AttachCardsTo(vault, stardust);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(effect);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, effect);
    }

    @Test
    public void MakeTenMenFeelLikeAHundredCancelsNightfallOnTable() {
        var scn = GetScenario();

        var effect = scn.GetLSCard("effect");
        var nightfall = scn.GetLSCard("nightfall");
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();

        scn.MoveLocationToTable(naboo);
        scn.AttachCardsTo(naboo, nightfall);
        scn.MoveCardsToLSSideOfTable(effect);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, nightfall);
    }

    @Test
    public void MakeTenMenFeelLikeAHundredCancelsNightfallBeingDeployed() {
        var scn = GetScenario();

        var effect = scn.GetLSCard("effect");
        var nightfall = scn.GetLSCard("nightfall");
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();

        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLSHand(nightfall);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(nightfall);
        scn.LSChooseCard(naboo);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, nightfall);
    }

    @Test
    public void MakeTenMenFeelLikeAHundredMakesSawASpy() {
        var scn = GetScenario();

        var effect = scn.GetLSCard("effect");
        var saw = scn.GetLSCard("saw");
        var trooper = scn.GetLSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, saw, trooper);
        assertFalse(scn.HasKeyword(saw, Keyword.SPY));
        scn.MoveCardsToLSSideOfTable(effect);
        assertTrue(scn.HasKeyword(saw, Keyword.SPY));
        assertFalse(scn.HasKeyword(trooper, Keyword.SPY));
    }

    private int CostToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
    scn.MoveLocationToTable(scn.GetLSCard("beach"));
    scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
    scn.MoveCardsToLSHand(card);
    scn.LSActivateForceCheat(8);
    scn.SkipToLSTurn(Phase.DEPLOY);
    int force = scn.GetLSForcePileCount();
    scn.LSDeployCard(card);
    scn.LSChooseCard(site);
    scn.PassAllResponses();
    assertAtLocation(site, card);
    return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MakeTenMenFeelLikeAHundredMakesRebelSpiesDeployForOneLessToScarif() {
        var scn = GetScenario();

        var spy = scn.GetLSCard("spy");
        var beach = scn.GetLSCard("beach");

        scn.StartGame();

        //Wyron Serper costs 2
        assertEquals(1, CostToDeploy(scn, spy, beach));
    }

    @Test
    public void MakeTenMenFeelLikeAHundredDoesNotMakeSpiesCostLessElsewhere() {
        var scn = GetScenario();

        var spy = scn.GetLSCard("spy");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        assertEquals(2, CostToDeploy(scn, spy, marketplace));
    }

    @Test
    public void MakeTenMenFeelLikeAHundredDoesNotMakeOtherRebelsCostLessToScarif() {
        var scn = GetScenario();

        var cal = scn.GetLSCard("cal");
        var beach = scn.GetLSCard("beach");

        scn.StartGame();

        //Cal Alder costs 2
        assertEquals(2, CostToDeploy(scn, cal, beach));
    }

    private void DrawBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl drawn) {
    var marketplace = scn.GetDSCard("starting-location");
    scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
    scn.MoveCardsToLocation(marketplace, scn.GetLSCard("saw"), scn.GetLSCard("trooper"), scn.GetDSCard("dstrooper"));
    scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("cal"));
    scn.DSActivateForceCheat(4);
    scn.SkipToPhase(Phase.BATTLE);
    scn.DSInitiateBattle(marketplace);
    scn.PassAllResponses();
    scn.PassWeaponsSegmentActions();
    scn.PassPowerSegmentActions();
    scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
    scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
    scn.MoveCardsToTopOfOwnReserveDeck(drawn);
    scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
    scn.LSChooseYes();
    scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
    scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    scn.DSPass();
    }

    @Test
    public void MakeTenMenFeelLikeAHundredMayRetrieveOneForceWhenYouDrawRebelSpyForDestiny() {
        var scn = GetScenario();

        var effect = scn.GetLSCard("effect");
        var spy = scn.GetLSCard("spy");
        var cal = scn.GetLSCard("cal");

        scn.StartGame();

        DrawBattleDestiny(scn, spy);
        scn.LSUseCardAction(effect);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, cal);
    }

    @Test
    public void MakeTenMenFeelLikeAHundredDoesNotRetrieveWhenOtherRebelIsDrawnForDestiny() {
        var scn = GetScenario();

        var effect = scn.GetLSCard("effect");
        var cal = scn.GetLSCard("cal");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();

        DrawBattleDestiny(scn, scn.GetLSCard("nonspy"));
        assertFalse(scn.LSCardActionAvailable(effect));
    }

    @Test
    public void MakeTenMenFeelLikeAHundredMayRetrieveOnlyOncePerBattle() {
        var scn = GetScenario();

        var effect = scn.GetLSCard("effect");
        var luke = scn.GetLSCard("luke");
        var kenobi = scn.GetLSCard("kenobi");
        var gift = scn.GetLSCard("gift");
        var spy = scn.GetLSCard("spy");
        var spy2 = scn.GetLSCard("spy2");
        var cal = scn.GetLSCard("cal");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLocation(marketplace, luke, kenobi, dstrooper);
        scn.MoveCardsToTopOfOwnLostPile(cal);
        scn.MoveCardsToLSHand(gift);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPlayCard(gift);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.MoveCardsToTopOfOwnReserveDeck(spy, spy2);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(effect);
        PassAllResponsesNeverOffering(scn, effect);
        //both spies were drawn
        assertInZone(Zone.USED_PILE, spy, spy2);
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
