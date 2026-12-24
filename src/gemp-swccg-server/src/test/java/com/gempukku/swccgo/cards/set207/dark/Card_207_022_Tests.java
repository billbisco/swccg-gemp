package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_207_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("quiggold", "207_22");
                    put("sidon", "207_24");
                    put("meson", "207_28");
                    put("boba", "206_9");
                    put("shuttle", "204_55");
                    put("dantooine", "1_282");
                    put("cantina", "1_290");
                    put("hondo", "205_13");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void QuiggoldStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("quiggold").getBlueprint();

        assertEquals("Quiggold", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Gabdorin pirate.", card.getLore());
        assertEquals(Species.GABDORIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PIRATE);
        }});
    }

    private VirtualTableScenario Space(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
        return scn;
    }

    @Test
    public void QuiggoldAddsTwoToPowerOfAnythingHePilots() {
        var scn = Space("shuttle");
        scn.BoardAsPilot(scn.GetDSCard("shuttle"), scn.GetDSCard("quiggold"));
        assertEquals(3 + 2, scn.GetPower(scn.GetDSCard("shuttle")));
    }

    @Test
    public void QuiggoldAddsTwoToDefenseValueOfMesonMartinetWhilePilotingIt() {
        //test1: he pilots it; test2: Sidon pilots it; test3: he pilots another starship; test4: he is only a passenger
        var scn = Space("meson");
        scn.BoardAsPilot(scn.GetDSCard("meson"), scn.GetDSCard("sidon"));
        int defense = scn.GetDefense(scn.GetDSCard("meson")); //test2
        assertEquals(scn.GetManeuver(scn.GetDSCard("meson")), defense);
        scn.BoardAsPassenger(scn.GetDSCard("meson"), scn.GetDSCard("quiggold"));
        assertEquals(defense, scn.GetDefense(scn.GetDSCard("meson"))); //test4
        scn = Space("meson");
        scn.BoardAsPilot(scn.GetDSCard("meson"), scn.GetDSCard("quiggold"));
        assertEquals(defense + 2, scn.GetDefense(scn.GetDSCard("meson"))); //test1
        scn = Space("shuttle");
        scn.BoardAsPilot(scn.GetDSCard("shuttle"), scn.GetDSCard("quiggold"));
        assertEquals(3, scn.GetDefense(scn.GetDSCard("shuttle"))); //test3
    }

    @Test
    public void QuiggoldIsForfeitPlusTwoWhilePresentWithSidon() {
        //test1: with another alien; test2: Sidon at another site; test3: present with Sidon; test4: Sidon gets nothing
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("quiggold"), scn.GetDSCard("boba"));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("quiggold"))); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("sidon"));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("quiggold"))); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sidon"));
        assertEquals(3 + 2, scn.GetForfeit(scn.GetDSCard("quiggold"))); //test3
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("sidon"))); //test4
    }

    private int DrainAt(VirtualTableScenario scn, String card, String rep) {
        scn.StartGame();
        if (rep != null) scn.gameState().setRep(VirtualTableScenario.DS, scn.GetDSCard(rep));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("cantina"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void QuiggoldAddsOneToForceDrainHereIfYouDidNotDeployAnObjective() {
        //test1: his site; test2: a site without him
        int icons = GetScenario().GetIconCount(GetScenario().GetDSCard("cantina"), Icon.LIGHT_FORCE);
        assertEquals(icons + 1, DrainAt(GetScenario(), "quiggold", null)); //test1
        assertEquals(icons, DrainAt(GetScenario(), "boba", null)); //test2
    }

    @Test
    public void QuiggoldAddsToForceDrainWithAnObjectiveOnlyIfYourRepIsAPirate() {
        //test1: an Objective and no Rep; test2: a Rep that is no pirate; test3: a pirate
        int icons = GetScenario().GetIconCount(GetScenario().GetDSCard("cantina"), Icon.LIGHT_FORCE);
        assertEquals(icons, DrainAt(ObjectiveScenario(), "quiggold", null)); //test1
        assertEquals(icons, DrainAt(ObjectiveScenario(), "quiggold", "boba")); //test2
        assertEquals(icons + 1, DrainAt(ObjectiveScenario(), "quiggold", "hondo")); //test3
    }

    private VirtualTableScenario ObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("quiggold", "207_22");
                    put("boba", "206_9");
                    put("cantina", "1_290");
                    put("hondo", "205_13");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
