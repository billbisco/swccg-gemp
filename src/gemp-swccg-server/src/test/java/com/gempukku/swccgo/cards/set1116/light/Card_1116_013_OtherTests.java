package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1116_013_OtherTests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "1116_13");
                    put("roar", "1116_14");
                    put("wookiee", "7_50");
                    put("falcon", "1_143");
                    put("forest", "7_121");
                    put("trooper", "1_28");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("kashSystem", "2_146");
                }},
                30, 30,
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
    public void ChewbaccaOfKashyyykVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("chewie").getBlueprint();
        assertEquals("Chewbacca Of Kashyyyk", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(1, bp.getDestiny(), scn.epsilon);
        assertEquals(7, bp.getPower(), scn.epsilon);
        assertEquals(2, bp.getAbility(), scn.epsilon);
        assertEquals(4, bp.getArmor(), scn.epsilon);
        assertEquals(6, bp.getDeployCost(), scn.epsilon);
        assertEquals(7, bp.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, bp.getSpecies());
        assertTrue(bp.hasPersona(Persona.CHEWIE));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void ChewbaccaOfKashyyykVAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var ship = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), ship);
        scn.BoardAsPilot(ship, scn.GetLSCard("chewie"));
        assertEquals(3 + 2, scn.GetPower(ship));
    }

    private int deployCost(boolean toKashyyyk) {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kashSystem"));
        scn.MoveLocationToTable(forest, scn.gameState().getLocationPlacement(scn.game(), forest, "Kashyyyk", null).getFirst());
        scn.MoveCardsToLSHand(chewie);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(chewie, toKashyyyk ? forest : scn.GetLSStartingLocation());
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void ChewbaccaOfKashyyykVDeploysForTwoLessToKashyyykOnly() {
        assertEquals(4, deployCost(true));
        assertEquals(6, deployCost(false));
    }

    @Test
    public void ChewbaccaOfKashyyykVStackedOnGrrrghrrrghMakesWookieesPowerAndForfeitPlusOne() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("roar"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee, trooper);
        int power = scn.GetPower(wookiee);
        int forfeit = scn.GetForfeit(wookiee);

        scn.StackCardsOn(scn.GetLSCard("roar"), scn.GetLSCard("chewie"));
        assertEquals(power + 1, scn.GetPower(wookiee));
        assertEquals(forfeit + 1, scn.GetForfeit(wookiee));
        assertEquals(1, scn.GetPower(trooper));
    }

    @Test
    public void ChewbaccaOfKashyyykVInPlayDoesNotAddToOtherWookiees() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee);
        int power = scn.GetPower(wookiee);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        assertEquals(power, scn.GetPower(wookiee));
        assertEquals(7, scn.GetPower(scn.GetLSCard("chewie")));
    }

    @Test
    public void ChewbaccaOfKashyyykVPowerIsDoubledWhileHit() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, chewie, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(7, scn.GetPower(chewie));
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertTrue(chewie.isHit());
        assertEquals(14, scn.GetPower(chewie));
    }

    /** Dark Side battles the given Light Side character while Chewie is at another site. */
    private int destiniesToPower(int cardsInHand, String character) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("vader"));
        for (int i = 1; i <= cardsInHand; i++) {
            scn.MoveCardsToLSHand(scn.GetLSFiller(i));
        }
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(cardsInHand, scn.GetLSHandCount());
        scn.DSInitiateBattle(site);
        return scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false);
    }

    @Test
    public void ChewbaccaOfKashyyykVAddsDestinyToPowerInBattleInvolvingYourWookieeWithEightCardsInHand() {
        assertEquals(1, destiniesToPower(8, "wookiee"));
        assertEquals(0, destiniesToPower(7, "wookiee"));
        assertEquals(0, destiniesToPower(8, "trooper"));
    }
}
