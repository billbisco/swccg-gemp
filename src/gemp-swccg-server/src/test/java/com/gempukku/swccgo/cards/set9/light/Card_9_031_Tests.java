package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "9_31");
                    put("red2", "2_70");
                    put("red4", "9_82");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("rebelpilot", "1_27");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("star", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wedge").getBlueprint();

        assertEquals("Wedge Antilles, Red Squadron Leader", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.WEDGE); }});
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderAddsThreeToPowerAndTwoToManeuverOfRed2Only() {
        var scn = GetScenario();
        //test1: Red 2; test2: another starship
        var red2 = scn.GetLSCard("red2");
        var red4 = scn.GetLSCard("red4");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), red2, red4);
        scn.BoardAsPilot(red2, scn.GetLSCard("wedge"));
        assertEquals(3 + 3, scn.GetPower(red2)); //test1
        assertEquals(4 + 2, scn.GetManeuver(red2));
        scn.BoardAsPilot(red4, scn.GetLSCard("rebelpilot"));
        assertEquals(4, scn.GetManeuver(red4));
    }

    private VirtualTableScenario Battle(boolean wedge, String wingman) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var red2 = scn.GetLSCard("red2");
        scn.StartGame();
        scn.MoveCardsToLocation(site, red2, scn.GetDSCard("star"));
        scn.BoardAsPilot(scn.GetDSCard("star"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(red2, scn.GetLSCard(wedge ? "wedge" : "rebelpilot"));
        if (!wingman.isEmpty()) {
            var ship = scn.GetLSCard(wingman.equals("luke") ? "red4" : "xwing");
            scn.MoveCardsToLocation(site, ship);
            scn.BoardAsPilot(ship, scn.GetLSCard(wingman));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        return scn;
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderDrawsOneBattleDestinyIfNotAbleToOtherwiseWhenPiloting() {
        //test1: Wedge alone, ability 3; test2: a Rebel Pilot
        assertEquals(1, Battle(true, "").GetLSBattleDestinyCount()); //test1
        assertEquals(0, Battle(false, "").GetLSBattleDestinyCount()); //test2
    }

    /** Says how many times Wedge may cancel a battle destiny when both players draw one. */
    private int DestiniesCanceled(String wingman) {
        var scn = Battle(true, wingman);
        var wedge = scn.GetLSCard("wedge");
        int canceled = 0;
        int destinies = 0;
        while (scn.IsActiveBattle() && !scn.GetCurrentDecision().getText().contains("damage segment")) {
            var player = scn.GetDecidingPlayer();
            var text = scn.GetCurrentDecision().getText();
            if (text.contains("battle destiny?")) {
                scn.PlayerChooseYes(player);
                destinies++;
            }
            else if (!text.contains("esponses"))
            break;
            else if (player.equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(wedge, "Cancel battle destiny")) {
                scn.LSUseCardAction(wedge, "Cancel battle destiny");
                canceled++;
            }
            else
            scn.PlayerPass(player);
        }
        assertEquals(2, destinies);
        return canceled;
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderMayCancelOneBattleDestinyPerBattleWithAnotherRedOrRogueSquadronPilot() {
        //test1: with Luke of Red Squadron, once although more destinies are drawn; test2: with a Rebel Pilot in an X-wing
        assertEquals(1, DestiniesCanceled("luke")); //test1
        assertEquals(0, DestiniesCanceled("rebelpilot")); //test2
    }
}
