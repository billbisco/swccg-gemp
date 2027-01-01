package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ravager", "204_28");
                    put("graveyard", "204_14");
                    put("rey", "204_9");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>(),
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
    public void RavagerCrashSiteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ravager").getBlueprint();

        assertEquals("Jakku: Ravager Crash Site", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("ravager")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("ravager")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side starts a turn with Luke on top of Lost Pile and the given character at the site. */
    private VirtualTableScenario StartTurnWith(String character) {
        var scn = GetScenario();
        var ravager = scn.GetLSCard("ravager");
        var graveyard = scn.GetLSCard("graveyard");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(ravager);
        scn.MoveCardsToLSSideOfTable(graveyard);
        scn.MoveCardsToLocation(ravager, scn.GetLSCard(character));
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        return scn;
    }

    @Test
    public void RavagerCrashSiteStacksTopCardOfLostPileOnGraveyardOfGiantsAtStartOfTurnWithScavenger() {
        var scn = StartTurnWith("rey");
        var ravager = scn.GetLSCard("ravager");
        var graveyard = scn.GetLSCard("graveyard");
        var luke = scn.GetLSCard("luke");
        scn.LSUseCardAction(ravager, "Stack card");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(graveyard, luke));
    }

    @Test
    public void RavagerCrashSiteLightSideGameTextIsCanceledWithoutScavenger() {
        var scn = StartTurnWith("trooper");
        assertFalse(scn.LSActionAvailable("Stack card"));
    }
}
