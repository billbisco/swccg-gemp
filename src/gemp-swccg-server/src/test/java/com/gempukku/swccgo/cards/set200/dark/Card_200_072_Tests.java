package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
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

import static org.junit.Assert.assertEquals;

/** 5D6-RA-7 (Fivedesix) */
public class Card_200_072_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "200_72"); // 5D6-RA-7 (Fivedesix)
                    put("walker", "3_157"); // Blizzard Walker
                    put("evax", "2_98"); // Officer Evax
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FiveDSixRASevenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("5D6-RA-7 (Fivedesix)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void FiveDSixRASevenAddsTwoToPowerOfWhatItPilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        assertEquals(6 + 2, scn.GetPower(scn.GetDSCard("walker")));
    }

    @Test
    public void FiveDSixRASevenAddsOneToPowerWhileWithOwnersLeader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSFiller(1));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("evax"));
        assertEquals(2 + 1, scn.GetPower(scn.GetDSCard("card")));
    }

    /** Luke draws the given battle destiny while the droid is at a Scomp link. */
    private void OpponentDraws(VirtualTableScenario scn, int destiny) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void FiveDSixRASevenMayActivateOneForceWhenOpponentDrawsDestinyOfOneToThree() {
        var scn = GetScenario();
        scn.StartGame();
        OpponentDraws(scn, 3);
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Activate 1 Force");
        scn.PassAllResponsesUntil("");
        assertEquals(before + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void FiveDSixRASevenMayDrawTopCardOfReserveDeckWhenOpponentDrawsDestinyOfFourToSix() {
        var scn = GetScenario();
        scn.StartGame();
        OpponentDraws(scn, 4);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Draw top card");
        scn.PassAllResponsesUntil("");
        assertEquals(1, scn.GetDSHandCount());
    }

    @Test
    public void FiveDSixRASevenMayRetrieveOneForceWhenOpponentDrawsDestinyOfSeven() {
        var scn = GetScenario();
        scn.StartGame();
        OpponentDraws(scn, 7);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve 1 Force");
        scn.PassAllResponsesUntil("");
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void FiveDSixRASevenMayRetrieveOneForceWhenOpponentDrawsDestinyOfZero() {
        var scn = GetScenario();
        scn.StartGame();
        OpponentDraws(scn, 0);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve 1 Force");
        scn.PassAllResponsesUntil("");
        assertEquals(1, scn.GetDSLostPileCount());
    }
}
