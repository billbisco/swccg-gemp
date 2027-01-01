package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_106_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("cadet", "106_16");
                    put("tarkin", "1_179");
                    put("sandtrooper", "7_201");
                    put("cadet2", "106_16");
                    put("felth", "2_106");
                    put("guard", "5_95");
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
    public void StormtrooperCadetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cadet").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
            add(Keyword.CADET);
        }});
    }

    /** Dark Side deploys the cadet to the site for exactly this much Force. */
    private void DSDeploysCadet(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var cadet = scn.GetDSCard("cadet");
        scn.MoveCardsToDSHand(cadet);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(cadet, site);
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void StormtrooperCadetDeploysFreeToSameSiteAsImperialLeader() {
        var scn = GetScenario();
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, tarkin);
        DSDeploysCadet(scn, site, 0);
    }

    @Test
    public void StormtrooperCadetDeploysForOneForceAwayFromImperialLeader() {
        var scn = GetScenario();
        //test1: the leader is at another site
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, tarkin);
        DSDeploysCadet(scn, chasm, 1); //test1
    }

    @Test
    public void StormtrooperCadetAddsOneToPowerOfOneNonUniqueImperialWarriorPresentUntilEndOfTurnOncePerTurn() {
        var scn = GetScenario();
        //test1: not a unique Imperial, an alien, a non-warrior or one elsewhere
        //test2: once per turn
        //test3: until the end of the turn
        var cadet = scn.GetDSCard("cadet");
        var sandtrooper = scn.GetDSCard("sandtrooper");
        var cadet2 = scn.GetDSCard("cadet2");
        var felth = scn.GetDSCard("felth");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        var elsewhere = scn.GetDSFiller(1);
        scn.MoveCardsToLocation(site, cadet, sandtrooper, felth, guard, cadet2);
        scn.MoveCardsToLocation(chasm, elsewhere);
        scn.SkipToPhase(Phase.CONTROL);
        int power = scn.GetPower(sandtrooper);
        var stormtrooper = scn.GetDSFiller(2);
        scn.MoveCardsToLocation(site, stormtrooper);
        scn.DSUseCardAction(cadet);
        assertTrue(scn.DSHasCardChoicesAvailable(sandtrooper, stormtrooper));
        assertTrue(scn.DSHasCardChoicesNotAvailable(felth, guard, cadet, cadet2, elsewhere)); //test1
        scn.DSChooseCard(sandtrooper);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(sandtrooper));
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(cadet)); //test2
        scn.SkipToLSTurn();
        assertEquals(power, scn.GetPower(sandtrooper)); //test3
    }

    /** Obi-Wan battles the cadet and a companion at the Marketplace; Light Side draws this for attrition and Dark Side forfeits the cadet. */
    private void DSForfeitsCadet(VirtualTableScenario scn, PhysicalCardImpl companion, int destiny, boolean darkMayDraw) {
        var obiwan = scn.GetLSCard("obiwan");
        var cadet = scn.GetDSCard("cadet");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, cadet, companion, obiwan);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PrepareLSDestiny(destiny);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponsesUntil(darkMayDraw ? "Do you want to draw" : "orfeit");
        if (darkMayDraw)
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("orfeit");
        scn.DSPayAttritionFromCardInPlay(cadet);
        scn.PassAllResponses();
    }

    @Test
    public void StormtrooperCadetAlsoSatisfiesAllRemainingAttritionWhenForfeitedWithImperialLeader() {
        var scn = GetScenario();
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        DSForfeitsCadet(scn, tarkin, 7, true);
        assertEquals(0, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void StormtrooperCadetAlsoSatisfiesAllRemainingAttritionWhenForfeitedWithNonCadetTrooper() {
        var scn = GetScenario();
        var sandtrooper = scn.GetDSCard("sandtrooper");

        scn.StartGame();
        DSForfeitsCadet(scn, sandtrooper, 7, false);
        assertEquals(0, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void StormtrooperCadetSatisfiesOnlyItsForfeitValueWhenForfeitedWithAnotherCadet() {
        var scn = GetScenario();
        var cadet2 = scn.GetDSCard("cadet2");

        scn.StartGame();
        DSForfeitsCadet(scn, cadet2, 7, false);
        assertEquals(7 - 1, scn.GetUnpaidDSAttrition());
    }
}
