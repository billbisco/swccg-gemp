package com.gempukku.swccgo.cards.set601.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Lando Calrissian, Unlikely Hero */
public class Card_601_050_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_50"); // Lando Calrissian, Unlikely Hero
                    put("luck", "601_49"); // Lady Luck
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("falcon", "1_143"); // Millennium Falcon
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LandoCalrissianUnlikelyHeroStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando Calrissian, Unlikely Hero", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SCOUNDREL);
        }});
    }

    @Test
    public void LandoCalrissianUnlikelyHeroDeploysSimultaneouslyWithLadyLuckFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("luck"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reveal to deploy");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luck"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("luck"));
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("luck"), scn.GetLSCard("card")));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroAddsBattleDestinyAndPowerWhilePiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("falcon")));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    private VirtualTableScenario GetBattle(String friend) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard(friend), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void LandoCalrissianUnlikelyHeroAddsBattleDestinyWithFemale() {
        assertEquals(2, GetBattle("leia").GetLSBattleDestinyCount());
        assertEquals(1, GetBattle("luke").GetLSBattleDestinyCount());
    }

    @Test
    public void LandoCalrissianUnlikelyHeroResetsForfeitToZeroWhenDestinyIsLessThanTwiceNumberOfScoundrels() {
        var scn = GetBattle("luke");
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Draw destiny");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void LandoCalrissianUnlikelyHeroDoesNothingWhenDestinyEqualsTwiceNumberOfScoundrels() {
        var scn = GetBattle("luke");
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Draw destiny");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
    }
}
