package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.setup;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * I Want That Map / And Now You'll Give It To Me as first printed (208_57o): the opponent may reveal any unique
 * (•) Resistance character, and nobody else, as the Resistance Agent.
 */
public class Card_208_057_TextStates_Tests {
    private static final String CARDS = "finn=204_6 rey=204_9 bb8=204_1 han=1_11 villager=204_13 luke=1_19";

    private static List<Boolean> choices(String objective, String agent, VirtualTableScenario[] result) {
        var shown = new ArrayList<Boolean>();
        var scn = table(CARDS, "vader=1_168 trooper1=204_40 trooper2=204_40", StartingSetup.DefaultLSGroundLocation,
                setup("objective=" + objective + " village=204_53 market=221_23 finish=208_40", s -> {
                    for (int i = 0; i < 12 && !s.LSDecisionAvailable("Choose Resistance Agent"); ++i)
                        s.DSChoose("Left");
                    for (String name : new String[]{"finn", "rey", "bb8", "han", "villager", "luke"})
                        shown.add(mayChoose(s, LS, s.GetLSCard(name)));
                    if (agent == null)
                        s.LSPass();
                    else
                        s.LSChooseCard(s.GetLSCard(agent));
                    s.PassAllResponses();
                }));
        scn.StartGame();
        result[0] = scn;
        return shown;
    }

    @Test
    public void IWantThatMapPrintedTextRevealsAUniqueResistanceCharacter() {
        //test1: not Han Solo, who may be revealed with the current card; test2: Rey is the Agent
        var scn = new VirtualTableScenario[1];
        assertEquals(List.of(true, true, false, true, false, false), choices("208_57", "finn", scn));
        assertEquals(List.of(true, true, false, false, false, false), choices("208_57o", "rey", scn)); //test1
        assertTrue(scn[0].HasKeyword(scn[0].GetLSCard("rey"), Keyword.RESISTANCE_AGENT)); //test2
        assertFalse(scn[0].HasKeyword(scn[0].GetLSCard("luke"), Keyword.RESISTANCE_AGENT));
    }

    @Test
    public void IWantThatMapPrintedTextMakesLukeTheAgentIfNobodyIsRevealedAndFlipsToItsOwnBack() {
        var result = new VirtualTableScenario[1];
        choices("208_57o", null, result);
        var scn = result[0];
        assertTrue(scn.HasKeyword(scn.GetLSCard("luke"), Keyword.RESISTANCE_AGENT));
        var objective = scn.GetDSCard("objective");
        assertState(objective.getBlueprint(), "208_57", "Printed", LocalDate.of(2018, 7, 8), "Deploy Tuanul Village, any other [Episode VII] location, and I Will Finish What You Started. Opponent may reveal a unique (•) Resistance character from Reserve Deck; that card is a Resistance Agent. Otherwise, Luke is a Resistance Agent and loses immunity to attrition. For remainder of game, non-[Episode VII] Dark Jedi are lost and Resistance Agents are immune to Set For Stun. Flip this card if your First Order characters control two battlegrounds and a Resistance Agent is not present at a battleground site.");
        scn.MoveCardsToLocation(scn.GetDSCard("village"), scn.GetDSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetDSCard("market"), scn.GetDSCard("trooper2"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(objective.isFlipped());
        assertEquals("208_57_BACK", objective.getBlueprint().getTextState().currentId());
        assertEquals("And Now You'll Give It To Me", objective.getBlueprint().getTitle());
    }
}
