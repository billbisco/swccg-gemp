package com.gempukku.swccgo.cards.set14.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_14_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "14_32");
                    put("fambaa", "14_59");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cantina", "1_290");
                    put("blaster", "1_317");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("outskirts", "1_292");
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
    public void GunganEnergyShieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Gungan Energy Shield", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void GunganEnergyShieldDeploysOnlyOnExteriorSite() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLSHand(shield);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(shield);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("cantina")));
    }

    /** The Effect at the site with Luke, Vader and an armed stormtrooper, with or without the Fambaa. */
    private VirtualTableScenario GetShieldScenario(boolean fambaa) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("outskirts"));
        scn.AttachCardsTo(site, scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.MoveCardsToLocation(fambaa ? site : scn.GetDSCard("outskirts"), scn.GetLSCard("fambaa"));
        return scn;
    }

    @Test
    public void GunganEnergyShieldPreventsWeaponsFromTargetingYourCharactersWhileFambaaHere() {
        //test1: the character may not be targeted, the vehicle may
        //test2: with the Fambaa at another site the character may be targeted
        for (boolean fambaa : new boolean[]{true, false}) {
            var scn = GetShieldScenario(fambaa);
            scn.EnsureDSForcePile(5);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            scn.DSUseCardAction(scn.GetDSCard("blaster"));
            assertEquals(!fambaa, scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))); //test1 //test2
            assertEquals(fambaa, scn.DSHasCardChoiceAvailable(scn.GetLSCard("fambaa")));
        }
    }

    @Test
    public void GunganEnergyShieldSubtractsOneFromOpponentsBattleDestinyDrawsWhileFambaaHere() {
        for (boolean fambaa : new boolean[]{true, false}) {
            var scn = GetShieldScenario(fambaa);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            scn.PrepareDSDestiny(3);
            scn.PrepareLSDestiny(3);
            scn.SkipToEndOfPowerSegment(true);
            // Vader adds 1 to each of Dark Side's battle destiny draws
            assertEquals(fambaa ? 3 : 4, scn.GetDSTotalDestiny());
            assertEquals(3, scn.GetLSTotalDestiny());
        }
    }

    @Test
    public void GunganEnergyShieldMakesLandspeedMovementCostOneMoreForAllCharactersWhileFambaaHere() {
        for (boolean fambaa : new boolean[]{true, false}) {
            var scn = GetShieldScenario(fambaa);
            var site = scn.GetDSStartingLocation();
            var other = scn.GetDSCard("outskirts");
            int cost = fambaa ? 2 : 1;
            //test1: opponent's character moving from here
            //test2: and back to here
            //test3: your character
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSMoveCard(scn.GetDSCard("trooper"), other);
            scn.PassAllResponses();
            assertEquals(force - cost, scn.GetDSForcePileCount()); //test1
            scn.EnsureLSForcePile(6);
            scn.SkipToLSTurn(Phase.MOVE);
            force = scn.GetLSForcePileCount();
            scn.LSMoveCard(scn.GetLSCard("luke"), other);
            scn.PassAllResponses();
            assertEquals(force - cost, scn.GetLSForcePileCount()); //test3
            scn.EnsureDSForcePile(6);
            scn.SkipToDSTurn(Phase.MOVE);
            force = scn.GetDSForcePileCount();
            scn.DSMoveCard(scn.GetDSCard("trooper"), site);
            scn.PassAllResponses();
            assertEquals(force - cost, scn.GetDSForcePileCount()); //test2
        }
    }
}
