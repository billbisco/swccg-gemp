package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("room", "1_123");
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("prison", "1_284");
                    put("tk", "1_194");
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
    public void DeathStarDetentionBlockControlRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("room").getBlueprint();

        assertEquals("Death Star: Detention Block Control Room", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarDetentionBlockControlRoomReleasesImprisonedCharactersIfYouControl() {
        for (boolean controls : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("room"));
            scn.MoveLocationToTable(scn.GetDSCard("prison"));
            scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("leia"), scn.GetDSCard("prison"));
            if (controls)
                scn.MoveCardsToLocation(scn.GetLSCard("room"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.CONTROL);
            if (scn.LSReleaseDecisionAvailable())
                scn.LSChooseRally();
            scn.PassAllResponses();
            assertEquals(!controls, scn.GetLSCard("leia").isImprisoned());
        }
    }

    @Test
    public void DeathStarDetentionBlockControlRoomForceDrainIsPlusOneIfYouControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("room"));
        scn.MoveCardsToLocation(scn.GetLSCard("room"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("room"));
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }
}
