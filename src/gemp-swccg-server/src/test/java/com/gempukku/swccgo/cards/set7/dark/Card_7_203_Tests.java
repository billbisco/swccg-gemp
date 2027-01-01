package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Sergeant Major Enfield */
public class Card_7_203_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "7_203"); // Sergeant Major Enfield
                    put("dst", "1_170"); // Death Star Trooper
                    put("dst2", "1_170"); // Death Star Trooper
                    put("charge", "1_274"); // Trooper Charge
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("warRoom", "1_287"); // Death Star: War Room
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SergeantMajorEnfieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sergeant Major Enfield", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.DEATH_STAR_TROOPER);
        }});
    }

    private VirtualTableScenario GetStartedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("warRoom"));
        return scn;
    }

    @Test
    public void SergeantMajorEnfieldPowerMinusOneWhenNotOnDeathStar() {
        var scn = GetStartedScenario();
        var enfield = scn.GetDSCard("card");
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), enfield);
        assertEquals(3, scn.GetPower(enfield));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), enfield);
        assertEquals(3 - 1, scn.GetPower(enfield));
    }

    /** Enfield and this trooper battle Han at the starting site. */
    private int GetBattleDestinies(String companion) {
        var scn = GetStartedScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard(companion), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void SergeantMajorEnfieldAddsOneBattleDestinyWithAnotherDeathStarTrooper() {
        assertEquals(0, GetBattleDestinies("trooper"));
        assertEquals(1, GetBattleDestinies("dst"));
    }

    /** The Force used to deploy a trooper to a site while Enfield is at the Detention Block Corridor. */
    private int GetForceUsed(String character, String site, String enfieldAt) {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetDSCard(enfieldAt), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(scn.GetDSCard(site));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(site), scn.GetDSCard(character));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SergeantMajorEnfieldYourDeathStarTroopersDeployMinusOneToSameDeathStarSite() {
        assertEquals(2 - 1, GetForceUsed("dst", "corridor", "corridor"));
        assertEquals(2, GetForceUsed("dst", "warRoom", "corridor"));
        assertEquals(1, GetForceUsed("trooper", "corridor", "corridor"));
    }

    /** Trooper Charge is played at the Detention Block Corridor while Enfield is at this site. */
    private Zone GetZoneOfTrooperCharge(String enfieldAt) {
        var scn = GetStartedScenario();
        var corridor = scn.GetDSCard("corridor");
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("dst"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(enfieldAt == null ? scn.GetDSStartingLocation() : scn.GetDSCard(enfieldAt), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("charge"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(corridor);
        scn.PassBattleStartResponses();
        scn.DSPlayCard(scn.GetDSCard("charge"));
        scn.DSChooseCard(scn.GetDSCard("dst"));
        scn.PassAllResponses();
        return scn.GetDSCard("charge").getZone();
    }

    @Test
    public void SergeantMajorEnfieldMakesTrooperChargeAUsedInterruptAtSameOrRelatedSite() {
        assertEquals(Zone.TOP_OF_USED_PILE, GetZoneOfTrooperCharge("corridor"));
        assertEquals(Zone.TOP_OF_USED_PILE, GetZoneOfTrooperCharge("warRoom"));
        assertEquals(Zone.TOP_OF_LOST_PILE, GetZoneOfTrooperCharge(null));
    }
}
