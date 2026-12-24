package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("along", "1_96");
                    put("jedi", "9_24");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cantina", "1_290");
                    put("one", "1_194");
                    put("two", "1_194");
                    put("three", "1_194");
                    put("vader", "1_168");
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
    public void MoveAlongStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("along").getBlueprint();

        assertEquals("Move Along...", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario BattleWith(String rebel, boolean adjacentSite) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (adjacentSite)
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLSHand(scn.GetLSCard("along"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(rebel), scn.GetDSCard("one"), scn.GetDSCard("two"), scn.GetDSCard("three"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        return scn;
    }

    private boolean LSGetsToPlay(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardPlayAvailable(scn.GetLSCard("along"));
            if (offeredNow)
            return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void MoveAlongMakesThatNumberOfAbilityOneCharactersLostIfTheyCannotMoveAway() {
        var scn = BattleWith("jedi", false);
        //test1: destiny 2, two troopers of Light Side's choice; costs 1 Force
        var site = scn.GetDSStartingLocation();
        assertTrue(LSGetsToPlay(scn));
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(scn.GetLSCard("along"));
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("one"), scn.GetDSCard("two"), scn.GetDSCard("three")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCards(scn.GetDSCard("one"), scn.GetDSCard("three"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSCard("one"));
        scn.PassAllResponses();
        while (scn.DSDecisionAvailable("Choose card to put on Lost Pile")) {
            scn.DSDecided(scn.DSGetCardChoices().getFirst());
            scn.PassAllResponses();
        }
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("one"))); //test1
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("three")));
        assertAtLocation(site, scn.GetDSCard("two"), scn.GetDSCard("vader"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void MoveAlongLetsCharacterMoveAwayForFree() {
        var scn = BattleWith("jedi", true);
        var one = scn.GetDSCard("one");
        assertTrue(LSGetsToPlay(scn));
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("along"));
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.LSChooseCard(one);
        scn.PassAllResponses();
        scn.DSExpectDecision("move away?");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("cantina"), one);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void MoveAlongNeedsYourJediPresentInBattle() {
        assertFalse(LSGetsToPlay(BattleWith("luke", false)));
    }
}
