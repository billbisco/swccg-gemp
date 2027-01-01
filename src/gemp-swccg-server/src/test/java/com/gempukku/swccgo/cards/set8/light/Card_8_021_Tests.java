package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_8_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lumat", "8_21");
                    put("sentry", "8_11");
                    put("bow", "8_87");
                    put("dense", "8_72");
                    put("great", "8_74");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void LumatStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lumat").getBlueprint();

        assertEquals("Lumat", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(Species.EWOK, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LumatDeploysOnlyOnEndor() {
        var scn = GetScenario();
        var lumat = scn.GetLSCard("lumat");
        var dense = scn.GetLSCard("dense");

        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveCardsToLSHand(lumat);
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(lumat);
        assertTrue(scn.LSHasCardChoiceAvailable(dense));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void LumatPowerAndForfeitAreIncreasedByLightSideIconsAtSameEndorSite() {
        var scn = GetScenario();
        var lumat = scn.GetLSCard("lumat");
        var dense = scn.GetLSCard("dense");
        //test1: 2 Light Side icons
        //test2: not at a Tatooine site
        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveCardsToLocation(dense, lumat);
        assertEquals(0 + 2, scn.GetPower(lumat)); //test1
        assertEquals(1 + 2, scn.GetForfeit(lumat));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lumat);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSStartingLocation()));
        assertEquals(0, scn.GetPower(lumat)); //test2
        assertEquals(1, scn.GetForfeit(lumat));
    }

    /** The Ewok Sentry fires Ewok Bow at Vader (defense value 6) with a destiny of 6 while Lumat is at the given site. */
    private boolean VaderIsHit(VirtualTableScenario scn, PhysicalCardImpl lumatsSite) {
        var lumat = scn.GetLSCard("lumat");
        var sentry = scn.GetLSCard("sentry");
        var bow = scn.GetLSCard("bow");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        scn.MoveCardsToLocation(dense, sentry, vader);
        scn.AttachCardsTo(sentry, bow);
        scn.MoveCardsToLocation(lumatsSite, lumat);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(dense);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(bow);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        return vader.isHit();
    }

    @Test
    public void LumatAddsOneToTotalWeaponDestinyOfYourEwokUsingEwokWeaponWhileOnEndor() {
        var scn = GetScenario();
        //test1: also from another Endor site
        assertTrue(VaderIsHit(scn, scn.GetLSCard("great"))); //test1
    }

    @Test
    public void LumatDoesNotAddToTotalWeaponDestinyWhileNotOnEndor() {
        var scn = GetScenario();
        assertFalse(VaderIsHit(scn, scn.GetDSStartingLocation()));
    }
}
