package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_079_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "9_24");
                    put("obi", "1_21");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("nomatch", "13_79");
                    put("maul", "11_54");
                    put("saber", "11_99");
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
    public void NoMatchForASithStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nomatch").getBlueprint();

        assertEquals("No Match For A Sith", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Battle(VirtualTableScenario scn) {
        var jedi = scn.GetLSCard("jedi");
        var han = scn.GetLSCard("han");
        var nomatch = scn.GetDSCard("nomatch");
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul, jedi, han);
        scn.MoveCardsToDSHand(nomatch);
        scn.DSActivateForceCheat(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
    }

    private void PlayWithDestinies(VirtualTableScenario scn, int dark1, int dark2, int light1, int light2) {
        var jedi = scn.GetLSCard("jedi");
        var nomatch = scn.GetDSCard("nomatch");
        scn.PrepareDSDestiny(dark1);
        scn.PrepareDSDestiny(dark2);
        scn.PrepareLSDestiny(light1);
        scn.PrepareLSDestiny(light2);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(nomatch);
        scn.DSChooseCard(jedi);
        for (int i = 0; i < 3; i++) {
            scn.PassAllResponses();
        }
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertTrue(scn.GetDSLostPile().contains(nomatch));
    }

    @Test
    public void NoMatchForASithJediIsPowerZeroWhenAnyDestiniesMatch() {
        var scn = GetScenario();
        //test1: the second Dark Side destiny equals the first Light Side destiny
        var jedi = scn.GetLSCard("jedi");
        var han = scn.GetLSCard("han");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.AttachCardsTo(maul, saber);
        Battle(scn);
        PlayWithDestinies(scn, 5, 3, 3, 1);
        assertEquals(0, scn.GetPower(jedi)); //test1
        assertEquals(3, scn.GetPower(han));
    }

    @Test
    public void NoMatchForASithJediKeepsPowerWhenNoDestiniesMatch() {
        var scn = GetScenario();
        var jedi = scn.GetLSCard("jedi");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.AttachCardsTo(maul, saber);
        Battle(scn);
        PlayWithDestinies(scn, 5, 3, 4, 1);
        assertEquals(6, scn.GetPower(jedi));
    }

    @Test
    public void NoMatchForASithNeedsMaulArmedWithLightsaber() {
        var scn = GetScenario();
        var nomatch = scn.GetDSCard("nomatch");

        Battle(scn);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(nomatch));
    }
}
