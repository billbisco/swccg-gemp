package com.gempukku.swccgo.cards.set209.light;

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
import static org.junit.Assert.assertTrue;

public class Card_209_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ruins", "209_28");
                    put("yavin", "1_135");
                    put("jungle", "1_137");
                }},
                new HashMap<>() {{
                    put("deathStar", "2_143");
                    put("superlaser", "2_161");
                    put("ignition", "2_130");
                    put("corridor", "1_284");
                    put("bay", "1_285");
                    put("warRoom", "1_287");
                    put("trooper", "1_194");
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
    public void Yavin4MassassiRuinsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ruins").getBlueprint();

        assertEquals("Yavin 4: Massassi Ruins", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("ruins")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("ruins")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_9);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void Yavin4MassassiRuinsDarkSideForceDrainIsMinusOneIfYavin4SystemOnTable() {
        var scn = GetScenario();
        var ruins = scn.GetLSCard("ruins");
        var yavin = scn.GetLSCard("yavin");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToLocation(ruins, trooper);
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), ruins, scn.DS), scn.epsilon);
        scn.MoveLocationToTable(yavin);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), ruins, scn.DS), scn.epsilon);
    }

    private int LossWhenYavin4IsBlownAway(String site) {
        var scn = GetScenario();
        var deathStar = scn.GetDSCard("deathStar");
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("warRoom"));
        scn.AttachCardsTo(deathStar, scn.GetDSCard("superlaser"));
        deathStar.setSystemOrbited("Yavin 4");
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        scn.PassAllResponsesUntil("Choose value for Z");
        scn.LSDecided(0);
        scn.PassAllResponses();
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(yavin.isBlownAway());
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void Yavin4MassassiRuinsReducesForceLossByFourWhenYavin4IsBlownAway() {
        //the loss is 2 for each Light Side icon at the locations lost; the two sites print different numbers of icons
        int icons = 2 * (GetScenario().GetLSIconsOnLocation(GetScenario().GetLSCard("ruins")) - GetScenario().GetLSIconsOnLocation(GetScenario().GetLSCard("jungle")));
        assertEquals(LossWhenYavin4IsBlownAway("jungle") + icons - 4, LossWhenYavin4IsBlownAway("ruins"));
    }
}
