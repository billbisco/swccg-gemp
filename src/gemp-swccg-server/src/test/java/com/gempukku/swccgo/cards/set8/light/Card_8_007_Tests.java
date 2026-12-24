package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_8_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kensaric", "8_7");
                    put("scout", "3_16");
                    put("trooper", "1_28");
                    put("goo", "7_62");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("pilot", "1_180");
                    put("walker", "104_5");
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
    public void CorporalKensaricStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kensaric").getBlueprint();

        assertEquals("Corporal Kensaric", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.KENSARIC));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    /** Force used by Dark Side to deploy the Imperial Pilot (deploy cost 2) to the site. */
    private int DeployCost(VirtualTableScenario scn, PhysicalCardImpl kensaricsSite, PhysicalCardImpl site, PhysicalCardImpl companion, boolean gooNeeTay) {
        var kensaric = scn.GetLSCard("kensaric");
        var goo = scn.GetLSCard("goo");
        var pilot = scn.GetDSCard("pilot");
        scn.StartGame();
        scn.MoveCardsToLocation(kensaricsSite, kensaric, companion);
        if (gooNeeTay) scn.MoveCardsToSideOfTable(VirtualTableScenario.DS, goo);
        scn.MoveCardsToDSHand(pilot);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(pilot, site);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CorporalKensaricWithYourOtherScoutAtExteriorBattlegroundSiteAddsTwoToDeployCostOfOpponentsCharactersToSameSite() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var trooper = scn.GetLSCard("trooper");
        //test1: with a Rebel Scout
        //test2: 1 with Goo Nee Tay on table
        //test3: with a trooper, who is no scout
        //test4: to another site
        assertEquals(2 + 2, DeployCost(scn, scn.GetDSStartingLocation(), scn.GetDSStartingLocation(), scout, false)); //test1
        var s = GetScenario();
        assertEquals(2 + 1, DeployCost(s, s.GetDSStartingLocation(), s.GetDSStartingLocation(), s.GetLSCard("scout"), true)); //test2
        s = GetScenario();
        assertEquals(2, DeployCost(s, s.GetDSStartingLocation(), s.GetDSStartingLocation(), s.GetLSCard("trooper"), false)); //test3
        s = GetScenario();
        assertEquals(2, DeployCost(s, s.GetDSStartingLocation(), s.GetLSStartingLocation(), s.GetLSCard("scout"), false)); //test4
    }

    @Test
    public void CorporalKensaricDoesNotAddToDeployCostAtInteriorSite() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");

        assertEquals(2, DeployCost(scn, scn.GetLSStartingLocation(), scn.GetLSStartingLocation(), scout, false));
    }

    @Test
    public void CorporalKensaricAddsTwoToDeployCostOfOpponentsVehiclesButNotOfYourOwnCharacters() {
        var scn = GetScenario();
        var kensaric = scn.GetLSCard("kensaric");
        var scout = scn.GetLSCard("scout");
        var luke = scn.GetLSCard("luke");
        var walker = scn.GetDSCard("walker");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), kensaric, scout);
        scn.MoveCardsToDSHand(walker);
        scn.MoveCardsToLSHand(luke);
        scn.EnsureDSForcePile(8);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(walker, scn.GetDSStartingLocation());
        assertEquals(4 + 2, force - scn.GetDSForcePileCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(luke, scn.GetDSStartingLocation());
        assertEquals(3, force - scn.GetLSForcePileCount());
    }
}
