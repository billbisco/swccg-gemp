package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ithorian", "6_20");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("scout", "8_102");
                    put("scout2", "8_102");
                    put("trooper", "1_194");
                    put("lostguy", "1_194");
                    put("recon", "1109_46");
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
    public void ScoutReconStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("recon").getBlueprint();
        assertEquals("Scout Recon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ScoutReconFindsOneOfYourMissingCharacters() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        var lostguy = scn.GetDSCard("lostguy");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lostguy);
        scn.MakeCardGoMissing(lostguy);
        scn.MoveCardsToDSHand(recon);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(lostguy.isMissing());
        scn.DSPlayCard(recon, "Find a missing character");
        scn.DSChooseCard(lostguy);
        scn.PassAllResponses();
        assertFalse(lostguy.isMissing());
        assertAtLocation(scn.GetDSStartingLocation(), lostguy);
        assertInZone(Zone.TOP_OF_USED_PILE, recon);
    }

    @Test
    public void ScoutReconCannotBePlayedOutsideBattleWithoutAMissingCharacter() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(recon);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(recon));
    }

    private VirtualTableScenario battle(String opponentsCharacter, String... yours) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(opponentsCharacter));
        for (String key : yours) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(key));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("recon"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void ScoutReconActivatesOneForceForEachOfYourParticipatingScouts() {
        var scn = battle("luke", "scout", "scout2", "trooper");
        int force = scn.GetDSForcePileCount();
        // no alien in this battle
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("recon"), "Add 3 to total battle destiny"));
        scn.DSPlayCard(scn.GetDSCard("recon"), "Activate 2 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ScoutReconAddsThreeToYourTotalBattleDestinyWhenYourImperialIsWithOpponentsAlien() {
        var scn = battle("ithorian", "trooper", "lostguy", "scout", "scout2");
        scn.DSPlayCard(scn.GetDSCard("recon"), "Add 3 to total battle destiny");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.SkipToDamageSegment(true);
        assertEquals(5, scn.GetDSTotalDestiny());
    }
}
