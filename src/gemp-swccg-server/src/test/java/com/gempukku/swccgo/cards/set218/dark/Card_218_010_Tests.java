package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("menace", "9_38");
                }},
                new HashMap<>() {{
                    put("hosnian", "218_10");
                    put("starkiller", "208_51");
                    put("hux", "204_41");
                    put("destroyer", "1_302");
                    put("tarkin", "1_179");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("objective", "208_57");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HosnianPrimeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hosnian").getBlueprint();

        assertEquals("Hosnian Prime", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetDSCard("hosnian")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("hosnian")));
        assertEquals(1, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_18);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HosnianPrimeLightSideGeneratesOneLessForceHereWhileStarkillerBaseOnTable() {
        var scn = GetScenario();
        var hosnian = scn.GetDSCard("hosnian");
        var starkiller = scn.GetDSCard("starkiller");

        scn.StartGame();
        scn.MoveLocationToTable(hosnian);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), hosnian, scn.LS), scn.epsilon);
        scn.MoveLocationToTable(starkiller);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), hosnian, scn.LS), scn.epsilon);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), hosnian, scn.DS), scn.epsilon);
    }

    private boolean IsMenaceFadesSuspended(boolean objective, String aboard) {
        var scn = GetScenario();
        var menace = scn.GetLSCard("menace");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hosnian"));
        scn.MoveCardsToLSSideOfTable(menace);
        if (objective)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("objective"));
        scn.MoveCardsToLocation(scn.GetDSCard("hosnian"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard(aboard));
        scn.SkipToPhase(Phase.CONTROL);
        return menace.isSuspended();
    }

    @Test
    public void HosnianPrimeSuspendsMenaceFadesWithEpisodeVIIObjectiveAndFirstOrderLeaderHere() {
        assertTrue(IsMenaceFadesSuspended(true, "hux"));
        assertFalse(IsMenaceFadesSuspended(false, "hux"));
        assertFalse(IsMenaceFadesSuspended(true, "tarkin"));
    }
}
