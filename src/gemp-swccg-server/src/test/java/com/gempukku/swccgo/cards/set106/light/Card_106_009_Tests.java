package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_106_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("z95", "106_9");
                    put("clouds", "5_85");
                    put("corvette", "1_140");
                    put("cloudCity", "5_77");
                    put("bespin", "5_76");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Z95HeadhunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("z95").getBlueprint();

        assertEquals("Z-95 Headhunter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.INDEPENDENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void Z95HeadhunterIsPowerAndManeuverPlusTwoAtNonUniqueCloudSectors() {
        var scn = GetScenario();
        var z95 = scn.GetLSCard("z95");
        var clouds = scn.GetLSCard("clouds");
        var cloudCity = scn.GetLSCard("cloudCity");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(cloudCity, z95);
        assertEquals(2, scn.GetPower(z95));
        assertEquals(4, scn.GetManeuver(z95));
        //Clouds makes starships power and maneuver -2
        scn.MoveCardsToLocation(clouds, z95);
        assertEquals(2, scn.GetPower(z95));
        assertEquals(4, scn.GetManeuver(z95));
        assertEquals(1, scn.GetLSAbilityAtLocation(clouds));
    }

    @Test
    public void Z95HeadhunterMayBeCarriedAboardStarshipsLikeAVehicle() {
        var scn = GetScenario();
        var z95 = scn.GetLSCard("z95");
        var corvette = scn.GetLSCard("corvette");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, corvette);
        scn.MoveCardsToLSHand(z95);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(z95);
        scn.LSChooseCard(corvette);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(corvette, z95));
    }
}
