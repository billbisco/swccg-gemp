package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_161_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wuta", "8_33");
                    put("wutaV", "225_10");
                    put("ewok", "8_12");
                    put("platform", "8_76");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("darkForest", "8_161");
                    put("yuzzum", "6_137");
                    put("trooper", "1_194");
                }},
                10,
                10,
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
    public void EndorDarkForestStatsAndKeywordsAreCorrect() {
        /**
         * Title: Endor: Dark Forest
         * Uniqueness: Unique
         * Side: Dark
         * Type: Location
         * Subtype: Site
         * Destiny: 0
         * Icons: Dark Force (2), Light Force (1), Exterior, Planet, Endor
         * Game Text (Light): Your Ewoks are each deploy +1 here. If your Ewok present, Force drain +1 here.
         * Game Text (Dark): Your Yuzzum are each power +1 here. If your Imperial is present, Force drain +1 here.
         * Set: Endor
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("darkForest").getBlueprint();

        assertEquals("Endor: Dark Forest", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.ENDOR);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("darkForest"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("darkForest"), Icon.LIGHT_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
    }

    @Test
    public void EndorDarkForestAddsOneToLSForceDrainWithOriginalEwokPresent() {
        var scn = GetScenario();
        InitiateLSForceDrain(scn, scn.GetLSCard("wuta"));

        assertEquals(3, scn.GetForceDrainTotal()); //2 dark icons + 1
    }

    @Test
    public void EndorDarkForestAddsOneToLSForceDrainWithVirtualEwokPresent() {
        var scn = GetScenario();
        InitiateLSForceDrain(scn, scn.GetLSCard("wutaV"));

        assertEquals(3, scn.GetForceDrainTotal()); //2 dark icons + 1
    }

    @Test
    public void EndorDarkForestDoesNotAddToLSForceDrainWithoutEwokPresent() {
        var scn = GetScenario();
        InitiateLSForceDrain(scn, scn.GetLSFiller(1));

        assertEquals(2, scn.GetForceDrainTotal()); //2 dark icons
    }

    private void InitiateLSForceDrain(VirtualTableScenario scn, PhysicalCardImpl character) {
        var darkForest = scn.GetDSCard("darkForest");

        scn.StartGame();
        scn.MoveLocationToTable(darkForest);
        scn.MoveCardsToLocation(darkForest, character);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(darkForest));
        scn.LSForceDrainAt(darkForest);
        scn.PassForceDrainStartResponses();
    }

    @Test
    public void EndorDarkForestMakesYourEwoksDeployPlusOneHere() {
        var scn = GetScenario();
        //test1: 1 more Force here than at another Endor site

        var ewok = scn.GetLSCard("ewok");
        var darkForest = scn.GetDSCard("darkForest");
        var platform = scn.GetLSCard("platform");

        scn.StartGame();
        scn.MoveLocationToTable(darkForest);
        scn.MoveLocationToTable(platform);
        scn.MoveCardsToLSHand(ewok);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(ewok);
        scn.LSChooseCard(darkForest);
        scn.PassAllResponses();
        assertAtLocation(darkForest, ewok);
        assertEquals(force - ewok.getBlueprint().getDeployCost() - 1, scn.GetLSForcePileCount(), scn.epsilon);

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("darkForest"));
        scn.MoveLocationToTable(scn.GetLSCard("platform"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ewok"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("ewok"));
        scn.LSChooseCard(scn.GetLSCard("platform"));
        scn.PassAllResponses();
        assertEquals(force - ewok.getBlueprint().getDeployCost(), scn.GetLSForcePileCount(), scn.epsilon);
    }

    @Test
    public void EndorDarkForestMakesYourYuzzumPowerPlusOneHereOnly() {
        var scn = GetScenario();

        var yuzzum = scn.GetDSCard("yuzzum");
        var trooper = scn.GetDSCard("trooper");
        var darkForest = scn.GetDSCard("darkForest");
        var platform = scn.GetLSCard("platform");

        scn.StartGame();
        scn.MoveLocationToTable(darkForest);
        scn.MoveLocationToTable(platform);
        scn.MoveCardsToLocation(darkForest, yuzzum, trooper);
        assertEquals(yuzzum.getBlueprint().getPower() + 1, scn.GetPower(yuzzum), scn.epsilon);
        assertEquals(1, scn.GetPower(trooper));
        scn.MoveCardsToLocation(platform, yuzzum);
        assertEquals(yuzzum.getBlueprint().getPower(), scn.GetPower(yuzzum), scn.epsilon);
    }

    /** Dark Side Force drains at Endor: Dark Forest with the named character there; returns the amount. */
    private int DarkSideForceDrain(VirtualTableScenario scn, String character) {
        var darkForest = scn.GetDSCard("darkForest");
        scn.StartGame();
        scn.MoveLocationToTable(darkForest);
        scn.MoveCardsToLocation(darkForest, scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(darkForest);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void EndorDarkForestAddsOneToDarkSideForceDrainWithImperialPresent() {
        //test1: 1 Light Side icon + 1 with an Imperial
        //test2: 1 with an alien
        assertEquals(2, DarkSideForceDrain(GetScenario(), "trooper")); //test1
        assertEquals(1, DarkSideForceDrain(GetScenario(), "yuzzum")); //test2
    }
}
