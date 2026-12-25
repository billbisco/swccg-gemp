package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droid", "1_24");
                    put("red5", "2_71");
                    put("corvette", "1_140");
                    put("yavin", "1_135");
                    put("luke", "1_19");
                }},
                new HashMap<>(),
                20,
                20,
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
    public void R2X2ArtooExtooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("droid").getBlueprint();

        assertEquals("R2-X2 (Artoo-Extoo)", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
        }});
    }

    @Test
    public void R2X2ArtooExtooAddsOneToPowerManeuverAndHyperspeedOfStarfighter() {
        var scn = GetScenario();
        var droid = scn.GetLSCard("droid");
        var red5 = scn.GetLSCard("red5");
        var corvette = scn.GetLSCard("corvette");
        var yavin = scn.GetLSCard("yavin");
        var luke = scn.GetLSCard("luke");

        //test2: aboard Red 5; test3: aboard a capital starship
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, red5, corvette);
        scn.BoardAsPilot(red5, luke);
        int power = scn.GetPower(red5);
        int maneuver = scn.GetManeuver(red5);
        int hyperspeed = scn.GetHyperspeed(red5);
        int corvettePower = scn.GetPower(corvette);
        scn.MoveCardsToLSHand(droid);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCardAndPassResponses(droid, red5);
        assertEquals(power + 1, scn.GetPower(red5)); //test2
        assertEquals(maneuver + 1, scn.GetManeuver(red5)); //test2
        assertEquals(hyperspeed + 1, scn.GetHyperspeed(red5)); //test2
        scn.BoardAsPassenger(corvette, droid);
        assertEquals(power, scn.GetPower(red5)); //test3
        assertEquals(corvettePower, scn.GetPower(corvette)); //test3
    }
}
