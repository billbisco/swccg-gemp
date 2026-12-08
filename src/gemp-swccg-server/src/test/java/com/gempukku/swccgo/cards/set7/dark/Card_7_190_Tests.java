package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.cards.AbstractSite;
import com.gempukku.swccgo.cards.legacy.MissionTestSupport;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Special Edition 7_190 Nal Hutta Operative. Printed: "...once during each of your control phases,
 * may deploy one site to Nal Hutta from Reserve Deck; reshuffle."
 */
public class Card_7_190_Tests {
    private static final String DEPLOY_SITE = "Deploy site from Reserve Deck";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("operative", "7_190");
                    put("nalhutta", "6_168");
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

    private static AbstractSite nalHuttaSite(String title) {
        return new AbstractSite(Side.DARK, title, Title.Nal_Hutta, Uniqueness.UNIQUE, ExpansionSet.SPECIAL_EDITION, Rarity.C1) {
            {
                addIcon(Icon.DARK_FORCE, 1);
                addIcon(Icon.LIGHT_FORCE, 1);
                addIcons(Icon.EXTERIOR_SITE, Icon.PLANET);
            }
        };
    }

    /** Starts the game with the operative at a Nal Hutta site and two more Nal Hutta sites in Dark Side's Reserve Deck. */
    private PhysicalCardImpl[] setup(VirtualTableScenario scn) {
        var operative = scn.GetDSCard("operative");
        scn.StartGame();
        MissionTestSupport.ensurePlanetLayout(scn, Title.Nal_Hutta, 3);
        scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        var palace = MissionTestSupport.putLocationOnTable(scn, 7190, scn.DS, nalHuttaSite("Nal Hutta: Test Palace"));
        var spaceport = MissionTestSupport.putInReserve(scn, 7191, scn.DS, nalHuttaSite("Nal Hutta: Test Spaceport"));
        var cantina = MissionTestSupport.putInReserve(scn, 7192, scn.DS, nalHuttaSite("Nal Hutta: Test Cantina"));
        scn.MoveCardsToLocation(palace, operative);
        return new PhysicalCardImpl[] { operative, spaceport, cantina };
    }

    private void deploySiteFromReserve(VirtualTableScenario scn, PhysicalCardImpl operative, PhysicalCardImpl site) {
        scn.DSUseCardAction(operative, DEPLOY_SITE);
        scn.DSChooseCard(site);
        if (scn.DSDecisionAvailable("On which side"))
            scn.DSChoose("Left");
        scn.PassAllResponses();
    }

    @Test
    public void NalHuttaOperativeStatsMatchPrint() {
        var scn = GetScenario();
        var card = scn.GetDSCard("operative").getBlueprint();

        assertEquals("Nal Hutta Operative", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertTrue(card.getGameText().contains("once during each of your control phases, may deploy one site to Nal Hutta from Reserve Deck"));
    }

    @Test
    public void NalHuttaOperativeDeploysSiteToNalHuttaDuringYourControlPhase() {
        //test1: the action is offered in Dark Side's control phase
        //test2: the chosen site from Reserve Deck deploys to Nal Hutta
        var scn = GetScenario();
        var cards = setup(scn);
        var operative = cards[0];
        var spaceport = cards[1];

        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertTrue(scn.DSCardActionAvailable(operative, DEPLOY_SITE)); //test1

        deploySiteFromReserve(scn, operative, spaceport);

        assertEquals(Zone.LOCATIONS, spaceport.getZone()); //test2
    }

    @Test
    public void NalHuttaOperativeSiteDeployIsOncePerControlPhase() {
        var scn = GetScenario();
        var cards = setup(scn);
        var operative = cards[0];
        var spaceport = cards[1];
        var cantina = cards[2];

        scn.SkipToDSTurn(Phase.CONTROL);
        deploySiteFromReserve(scn, operative, spaceport);

        assertEquals(Zone.LOCATIONS, spaceport.getZone());
        assertEquals(Zone.RESERVE_DECK, cantina.getZone());
        if (scn.AwaitingLSControlPhaseActions())
            scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(operative, DEPLOY_SITE));
    }

    @Test
    public void NalHuttaOperativeMayNotDeploySiteDuringDeployPhase() {
        var scn = GetScenario();
        var cards = setup(scn);
        var operative = cards[0];
        var spaceport = cards[1];

        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertEquals(Zone.RESERVE_DECK, spaceport.getZone());
        assertFalse(scn.DSCardActionAvailable(operative, DEPLOY_SITE));
    }
}
