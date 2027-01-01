package com.gempukku.swccgo.cards.set11.light;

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

public class Card_11_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("arena", "11_44");
                    put("anakin", "11_47");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bolt", "11_96");
                    put("boonta", "11_79");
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
    public void TatooinePodraceArenaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("arena").getBlueprint();

        assertEquals("Tatooine: Podrace Arena", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader (and Luke, if both are here) is at the Podrace Arena during a Podrace; the given player has a race total. */
    private VirtualTableScenario Race(String racer, boolean both) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.MoveCardsToLocation(scn.GetLSCard("arena"), scn.GetDSCard("bolt"), scn.GetDSCard("boonta"), scn.GetLSCard("anakin"), scn.GetDSCard("vader"));
        if (both)
            scn.MoveCardsToLocation(scn.GetLSCard("arena"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("boonta"));
        scn.PassAllResponses();
        if (racer.equals("dark")) {
            scn.StackCardsOn(scn.GetDSCard("bolt"), scn.GetDSDestiny(2));
            scn.GetDSDestiny(2).setRaceDestinyForPlayer(scn.DS);
        }
        if (racer.equals("light")) {
            scn.StackCardsOn(scn.GetLSCard("anakin"), scn.GetLSDestiny(1));
            scn.GetLSDestiny(1).setRaceDestinyForPlayer(scn.LS);
        }
        scn.LSPass();
        return scn;
    }

    @Test
    public void TatooinePodraceArenaPreventsForceDrainsHereWhileEitherRaceTotalIsMoreThanZero() {
        for (String racer : new String[]{"nobody", "dark", "light"}) {
            var scn = Race(racer, false);
            assertEquals(racer.equals("nobody"), scn.DSForceDrainAvailable(scn.GetLSCard("arena")));
        }
    }

    @Test
    public void TatooinePodraceArenaPreventsBattlesHereWhileEitherRaceTotalIsMoreThanZero() {
        for (String racer : new String[]{"nobody", "dark", "light"}) {
            var scn = Race(racer, true);
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(racer.equals("nobody"), scn.DSCanInitiateBattle(scn.GetLSCard("arena")));
        }
    }
}
