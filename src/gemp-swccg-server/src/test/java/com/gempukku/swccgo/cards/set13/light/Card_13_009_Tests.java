package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("card", "13_9");
                }},
                new HashMap<>() {{
                    put("tagge", "1_178");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("labria", "1_184");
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
    public void ChewieEnragedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Chewie, Enraged", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.REFLECTIONS_III);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.MAINTENANCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertTrue(card.hasPersona(Persona.CHEWIE));
    }


    @Test
    public void ChewieEnragedArmorIs4PlusNumberOfImperialsPresent() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("labria"));
        assertEquals(4, scn.GetArmor(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tagge"), scn.GetDSCard("vader"));
        assertEquals(6, scn.GetArmor(scn.GetLSCard("card")));
    }

    private int totalBattleDestinyWith(String friend) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard(friend), scn.GetDSCard("tagge"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void ChewieEnragedAdds2ToBattleDestinyWithLeiaButNotLuke() {
        var scn = GetScenario();
        assertEquals(5, totalBattleDestinyWith("leia"));
        assertEquals(3, totalBattleDestinyWith("luke"));
    }

    @Test
    public void ChewieEnragedCancelsGameTextOfImperialOfPowerLessThan5UntilEndOfTurn() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("tagge"), scn.GetDSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("labria"));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("tagge")));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel an Imperial's game text");
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("vader"), scn.GetDSCard("labria")));
        scn.LSChooseCard(scn.GetDSCard("tagge"));
        scn.PassAllResponses();
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("tagge")));
        scn.SkipToPhase(Phase.DRAW);
        scn.EnsureLSForcePile(3);
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("tagge")));
        scn.PassDrawActions();
        scn.LSChooseAction("Restore");
        scn.PassAllResponses();
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("tagge")));
    }

    private VirtualTableScenario endOfYourTurn(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(force);
        scn.PassDrawActions();
        scn.LSExpectDecision("Choose maintenance option");
        return scn;
    }


    @Test
    public void ChewieEnragedRecycledAtEndOfYourTurnByLosing1Force() {
        var scn = GetScenario();
        scn = endOfYourTurn(3);
        scn.LSChoose("recycle");
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void ChewieEnragedSacrificedAtEndOfYourTurnIsPlacedOutOfPlay() {
        var scn = GetScenario();
        scn = endOfYourTurn(3);
        scn.LSChoose("Sacrifice");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("card"));
    }

    @Test
    public void ChewieEnragedMaintainedAtEndOfYourTurnByUsing2Force() {
        var scn = GetScenario();
        scn = endOfYourTurn(3);
        scn.LSChoose("Use 2 Force");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSForcePileCount());
    }
}
