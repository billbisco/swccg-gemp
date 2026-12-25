package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Naboo: Theed Palace Generator Core (Dark, printed) */
public class Card_13_077o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "13_77o"); // ?
                    put("vader", "1_168"); // Darth Vader
                    put("vadersSaber", "1_324"); // Vader's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheedPalaceGeneratorCorePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Naboo: Theed Palace Generator Core", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(3, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
    }
    /** Vader's Lightsaber hits the given character here. */
    private VirtualTableScenario GetHit(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard(target));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vadersSaber"));
        scn.AttachCardsTo(scn.GetLSCard(target), scn.GetLSCard("saber"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("card"));
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("vadersSaber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TheedPalaceGeneratorCorePrintedPlacesHitCharacterOfAbilityLessThanFiveInUsedPileWithCardsOnIt() {
        var scn = GetHit("luke");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("luke"), scn.GetLSCard("saber"));
    }

    @Test
    public void TheedPalaceGeneratorCorePrintedLeavesHitCharacterOfHigherAbility() {
        var scn = GetHit("obiwan");
        assertAtLocation(scn.GetDSCard("card"), scn.GetLSCard("obiwan"));
        assertTrue(scn.GetLSCard("obiwan").isHit());
    }
}
