package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_222_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("aplek", "222_2");
                    put("buzzard", "222_11");
                    put("effect", "11_68");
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
    public void AplekStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aplek").getBlueprint();

        assertEquals("Ap'lek", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_22);
            add(Icon.EPISODE_VII);
            add(Icon.MAINTENANCE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.FIRST_ORDER);
            add(Icon.MAINTENANCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.KNIGHT_OF_REN);
        }});
    }

    private VirtualTableScenario LightInitiatesBattle(boolean aboardBuzzard) {
        var scn = GetScenario();
        var aplek = scn.GetDSCard("aplek");
        var buzzard = scn.GetDSCard("buzzard");
        var effect = scn.GetDSCard("effect");
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.SkipToLSTurn(Phase.CONTROL);
        if (aboardBuzzard) {
            scn.MoveCardsToLocation(tatooine, buzzard, xwing);
            scn.BoardAsPilot(buzzard, aplek);
        }
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aplek, luke);
        scn.MoveCardsToTopOfDSLostPile(effect);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(aboardBuzzard ? tatooine : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void AplekRetrievesForceAndAddsItsDestinyToPowerWhenOpponentInitiatesBattle() {
        var scn = LightInitiatesBattle(false);
        var aplek = scn.GetDSCard("aplek");
        var effect = scn.GetDSCard("effect");
        assertInZone(Zone.USED_PILE, effect);
        assertEquals(10, scn.GetPower(aplek));
    }

    @Test
    public void AplekAddsDestinyToPowerOfNightBuzzardWhenPilotingIt() {
        var scn = LightInitiatesBattle(true);
        var aplek = scn.GetDSCard("aplek");
        var buzzard = scn.GetDSCard("buzzard");
        assertEquals(5, scn.GetPower(aplek));
        assertEquals(9, scn.GetPower(buzzard));
    }

    @Test
    public void AplekAddsOneBattleDestiny() {
        // ability 3 alone draws none
        assertEquals(1, LightInitiatesBattle(false).GetDSBattleDestinyCount());
    }
}
