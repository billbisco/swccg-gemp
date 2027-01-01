package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_3_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grenade", "3_73");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("pilot", "1_180");
                    put("rifle", "1_312");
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
    public void ConcussionGrenadeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("grenade").getBlueprint();

        assertEquals("Concussion Grenade", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ConcussionGrenadeDeploysOnYourWarriorForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("grenade"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("grenade"));
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("rebel"), scn.GetLSCard("grenade")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    /** Luke throws the grenade at his site, where a Stormtrooper with a Blaster Rifle, a Rebel Trooper and an Imperial Pilot are. */
    private VirtualTableScenario Throw(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetDSCard("tk"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("tk"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("grenade"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("grenade"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 12; ++i) {
            scn.PassAllResponses();
            var decision = scn.GetCurrentDecision();
            if (decision.getText().contains("Choose card to be lost"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), decision.getDecisionParameters().get("cardId")[0]);
            else if (decision.getText().contains("to put on Lost Pile"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), decision.getDecisionParameters().get("cardId")[0]);
            else
                break;
        }
        return scn;
    }

    @Test
    public void ConcussionGrenadeMakesCardsWithDrawnDestinyNumberLost() {
        var scn = Throw(3);
        //Imperial Pilot (destiny 3) and Blaster Rifle (destiny 3) are lost; destiny 1 cards are not
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("pilot")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("rifle")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("grenade")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetDSCard("tk"));
    }

    @Test
    public void ConcussionGrenadeOnlyLosesYourWarriorWhenDestinyIsZero() {
        var scn = Throw(0);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("grenade")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("tk"), scn.GetDSCard("pilot"));
    }
}
