package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_112_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeders", "1_112");
                    put("droid", "1_18");
                    put("landspeeder", "1_149");
                    put("wioslea", "1_33");
                    put("eisley", "1_133");
                }},
                new HashMap<>()
        );
    }

    @Test
    public void SpaceportSpeedersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("speeders").getBlueprint();

        assertEquals("Spaceport Speeders", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SpaceportSpeedersSellsDroidAtMosEisleyForTwoDestiny() {
        var scn = GetScenario();
        var speeders = scn.GetLSCard("speeders");
        var droid = scn.GetLSCard("droid");
        var eisley = scn.GetLSCard("eisley");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, droid);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(speeders);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(speeders);
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertEquals(force + 3 + 2, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, droid);
    }

    @Test
    public void SpaceportSpeedersDrawsThreeDestinyForLukesLandspeeder() {
        var scn = GetScenario();
        var speeders = scn.GetLSCard("speeders");
        var landspeeder = scn.GetLSCard("landspeeder");
        var eisley = scn.GetLSCard("eisley");

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, landspeeder);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLSHand(speeders);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(speeders);
        scn.LSChooseCard(landspeeder);
        scn.PassAllResponses();
        assertEquals(force + 1 + 3 + 2, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, landspeeder);
    }

    @Test
    public void SpaceportSpeedersSellsAtSameSiteAsWiosleaButNotElsewhere() {
        var scn = GetScenario();
        var speeders = scn.GetLSCard("speeders");
        var droid = scn.GetLSCard("droid");
        var landspeeder = scn.GetLSCard("landspeeder");
        var wioslea = scn.GetLSCard("wioslea");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, droid);
        scn.MoveCardsToLocation(lsSite, wioslea, landspeeder);
        scn.MoveCardsToLSHand(speeders);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(speeders);
        assertTrue(scn.LSHasCardChoiceAvailable(landspeeder));
        assertFalse(scn.LSHasCardChoiceAvailable(droid));
    }
}
