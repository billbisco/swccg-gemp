package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ithorian", "6_20");
                    put("momaw", "1_20");
                    put("audience", "6_81");
                    put("jungle", "4_86");
                    put("forest", "8_72");
                    put("swamp", "4_87");
                    put("bunker", "8_70");
                    put("landing", "8_76");
                }},
                new HashMap<>() {{
                    put("rat", "7_215");
                    put("dewback", "6_139");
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
    public void IthorianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ithorian").getBlueprint();

        assertEquals("Ithorian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ITHORIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void IthorianPowerAndForfeitPlusTwoWhileMomawNadonAtAudienceChamber() {
        var scn = GetScenario();
        var ithorian = scn.GetLSCard("ithorian");
        var momaw = scn.GetLSCard("momaw");
        var audience = scn.GetLSCard("audience");
        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ithorian, momaw);
        assertEquals(1, scn.GetPower(ithorian)); //Momaw Nadon elsewhere
        assertEquals(2, scn.GetForfeit(ithorian));
        scn.MoveCardsToLocation(audience, momaw);
        assertEquals(3, scn.GetPower(ithorian));
        assertEquals(4, scn.GetForfeit(ithorian));
    }

    private int DarkIcons(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.GetIconCount(site, Icon.DARK_FORCE);
    }

    private int LightIcons(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.GetIconCount(site, Icon.LIGHT_FORCE);
    }

    @Test
    public void IthorianAddsOneIconOfEachSideAtJungleSwampForestAndExteriorEndorSites() {
        var scn = GetScenario();
        //test1: jungle, swamp, forest and another exterior Endor site
        //test2: not an interior Endor site
        //test3: not another exterior site
        //test4: only the site where he is
        var ithorian = scn.GetLSCard("ithorian");
        var jungle = scn.GetLSCard("jungle");
        var swamp = scn.GetLSCard("swamp");
        var forest = scn.GetLSCard("forest");
        var landing = scn.GetLSCard("landing");
        var bunker = scn.GetLSCard("bunker");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        for (var site : new PhysicalCardImpl[] {jungle, swamp, forest, landing, bunker})
            scn.MoveLocationToTable(site);
        for (var site : new PhysicalCardImpl[] {jungle, swamp, forest, landing}) {
            int dark = DarkIcons(scn, site);
            int light = LightIcons(scn, site);
            scn.MoveCardsToLocation(site, ithorian);
            assertEquals(dark + 1, DarkIcons(scn, site)); //test1
            assertEquals(light + 1, LightIcons(scn, site)); //test1
            assertEquals(1, DarkIcons(scn, bunker)); //test4
        }
        int dark = DarkIcons(scn, market);
        scn.MoveCardsToLocation(bunker, ithorian);
        assertEquals(1, DarkIcons(scn, bunker)); //test2
        scn.MoveCardsToLocation(market, ithorian);
        assertEquals(dark, DarkIcons(scn, market)); //test3
    }

    /** May the Dark Side creature at the site attack the character there? */
    private boolean MayAttack(VirtualTableScenario scn, String creatureName, boolean ithorianPresent) {
        var ithorian = scn.GetLSCard("ithorian");
        var momaw = scn.GetLSCard("momaw");
        var market = scn.GetDSStartingLocation();
        var creature = scn.GetDSCard(creatureName);
        scn.StartGame();
        scn.MoveCardsToLocation(market, momaw, creature);
        scn.MoveCardsToLocation(ithorianPresent ? market : scn.GetLSStartingLocation(), ithorian);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        return scn.DSCardActionAvailable(creature, "attack");
    }

    @Test
    public void IthorianPreventsSelectiveCreaturesFromAttackingWherePresent() {
        var scn = GetScenario();
        assertTrue(MayAttack(scn, "rat", false));
        assertFalse(MayAttack(GetScenario(), "rat", true));
    }

    @Test
    public void IthorianDoesNotPreventOtherCreaturesFromAttacking() {
        var scn = GetScenario();
        assertTrue(MayAttack(scn, "dewback", true));
    }
}
