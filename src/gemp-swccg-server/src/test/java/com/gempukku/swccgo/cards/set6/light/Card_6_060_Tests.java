package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("feeling", "6_60");
                    put("artoo", "2_14");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                    put("banthadroid", "1_32");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("droid", "1_193");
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
    public void ArtooIHaveABadFeelingAboutThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("feeling").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Light Side starts a battle with Luke and the cards against Vader and his droid. */
    private void LSBattlesWith(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var feeling = scn.GetLSCard("feeling");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var droid = scn.GetDSCard("droid");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(feeling);
        scn.MoveCardsToLocation(site, vader, droid, luke);
        scn.MoveCardsToLocation(site, cards);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void ArtooIHaveABadFeelingAboutThisUsesDestinyNumberOfYourDroidInBattleInsteadOfDrawing() {
        var scn = GetScenario();
        //test1: only your droids in the battle may be chosen
        //test2: C-3PO's destiny number 3 is the battle destiny
        //test3: no card leaves the Reserve Deck
        var feeling = scn.GetLSCard("feeling");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");
        var banthadroid = scn.GetLSCard("banthadroid");
        var luke = scn.GetLSCard("luke");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), banthadroid);
        LSBattlesWith(scn, artoo, threepio);
        int reserve = scn.GetLSReserveDeckCount();
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSPlayCard(feeling, "Substitute destiny");
        assertTrue(scn.LSHasCardChoicesAvailable(artoo, threepio)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(droid, banthadroid, luke));
        scn.LSChooseCard(threepio);
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny()); //test2
        assertEquals(reserve, scn.GetLSReserveDeckCount()); //test3
        assertInZone(Zone.LOST_PILE, feeling);
    }

    @Test
    public void ArtooIHaveABadFeelingAboutThisCannotSubstituteWithoutYourDroidInBattle() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var artoo = scn.GetLSCard("artoo");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        LSBattlesWith(scn);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("ABOUT_TO_DRAW");
        assertFalse(scn.LSCardPlayAvailable(feeling));
    }

    @Test
    public void ArtooIHaveABadFeelingAboutThisCannotSubstituteForOpponentsBattleDestiny() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        LSBattlesWith(scn, threepio);
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("ABOUT_TO_DRAW");
        assertFalse(scn.LSCardPlayAvailable(feeling));
    }

    @Test
    public void ArtooIHaveABadFeelingAboutThisAddsOneToAttritionAgainstOpponentForEachOfYourDroidsInBattle() {
        var scn = GetScenario();
        //test1: battle destiny 2 and two droids: attrition of 4 against Dark Side
        var feeling = scn.GetLSCard("feeling");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");
        var banthadroid = scn.GetLSCard("banthadroid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), banthadroid);
        LSBattlesWith(scn, artoo, threepio);
        scn.PrepareLSDestiny(2);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseNo();
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(feeling, "Add 2"));
        assertEquals(2, scn.GetUnpaidDSAttrition());
        scn.LSPlayCard(feeling, "Add 2 to attrition");
        scn.PassAllResponses();
        assertEquals(2 + 2, scn.GetUnpaidDSAttrition()); //test1
    }

    @Test
    public void ArtooIHaveABadFeelingAboutThisStopsOpponentDrawingBattleDestinyWhenArtooAndThreepioAreInBattleTogether() {
        var scn = GetScenario();
        //test1: Dark Side is not offered a battle destiny draw
        //test2: Light Side still can
        var feeling = scn.GetLSCard("feeling");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        LSBattlesWith(scn, artoo, threepio);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.LSPlayCard(feeling, "draw no battle destiny");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSBattleDestinyLimit()); //test1
        scn.SkipToPowerSegment();
        scn.LSChooseYes(); //test2
        scn.PassAllResponses();
        assertFalse(scn.DSDecisionAvailable("battle destiny?")); //test1
        assertInZone(Zone.LOST_PILE, feeling);
    }

    @Test
    public void ArtooIHaveABadFeelingAboutThisCannotStopBattleDestinyWithOnlyOneOfThemInBattle() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), threepio);
        LSBattlesWith(scn, artoo);
        assertFalse(scn.LSCardPlayAvailable(feeling));
    }
}
