package com.gempukku.swccgo.cards.set110.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Zuckuss In Mist Hunter */
public class Card_110_012o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_145"); // Red 3
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "5_7"); // Princess Leia
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "110_12o");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ZuckussInMistHunterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Zuckuss In Mist Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(3, card.getPassengerCapacity());
    }

    private VirtualTableScenario GetBattle(boolean leiaPiloting) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"), scn.GetLSCard("xwing"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        if (leiaPiloting)
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        else
            scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(3);
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(true);
        return scn;
    }

    @Test
    public void ZuckussInMistHunterPrintedOpponentsTotalBattleDestinyIsZeroUnlessTheyHaveTotalAbilityOfMoreThanSixPiloting() {
        var scn = GetBattle(false);
        assertEquals(0, scn.GetLSTotalDestiny());
        assertEquals(3, scn.GetDSTotalDestiny());
        scn = GetBattle(true);
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void ZuckussInMistHunterPrintedPermanentPilotZuckussProvidesAbilityOfFourAndAddsTwoToPower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"));
        assertEquals(4, scn.GetDSAbilityAtLocation(scn.GetLSCard("tatooine")));
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("card")));
    }
}
