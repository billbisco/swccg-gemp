package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("restrictedDeployment", "1_61");
                    put("rebelWarrior", "1_28");
                }},
                new HashMap<>() {{
                    put("warrior", "1_194"); //Stormtrooper, deploy 1
                    put("droid", "1_163"); //5D6-RA-7, not a warrior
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
    public void RestrictedDeploymentStatsAndKeywordsAreCorrect() {
        /**
         * Title: Restricted Deployment
         * Uniqueness: Unique
         * Side: Light
         * Type: Effect
         * Destiny: 3
         * Icons: Effect
         * Game Text: Use 3 Force to deploy on opponent's side of table. All opponent's warriors are deploy +1.
         * Set: Premiere
         * Rarity: U1
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("restrictedDeployment").getBlueprint();

        assertEquals(Title.Restricted_Deployment, card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    @Test
    public void RestrictedDeploymentCosts3ForceAndGoesToOpponentsSideOfTable() {
        var scn = GetScenario();
        var restrictedDeployment = scn.GetLSCard("restrictedDeployment");
        scn.StartGame();
        scn.MoveCardsToLSHand(restrictedDeployment);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(restrictedDeployment);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, restrictedDeployment);
        assertEquals(scn.DS, restrictedDeployment.getZoneOwner());
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedDeploymentAdds1ToDeployCostOfOpponentsWarriorsOnly() {
        //test1: opponent's warrior pays 1 + 1
        //test2: opponent's droid pays its own cost
        //test3: your own warrior pays its own cost
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var warrior = scn.GetDSCard("warrior");
        var droid = scn.GetDSCard("droid");
        var rebelWarrior = scn.GetLSCard("rebelWarrior");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("restrictedDeployment"));
        scn.MoveCardsToDSHand(warrior, droid);
        scn.MoveCardsToLSHand(rebelWarrior);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(2, ForceUsedToDeploy(scn, warrior, site)); //test1
        scn.LSPass();
        assertEquals(droid.getBlueprint().getDeployCost(), ForceUsedToDeploy(scn, droid, site), scn.epsilon); //test2

        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(rebelWarrior, scn.GetLSStartingLocation());
        assertAtLocation(scn.GetLSStartingLocation(), rebelWarrior);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test3
    }

    private int ForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, site);
        assertAtLocation(site, card);
        return force - scn.GetDSForcePileCount();
    }
}
