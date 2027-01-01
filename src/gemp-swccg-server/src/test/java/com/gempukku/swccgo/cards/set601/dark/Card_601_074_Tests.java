package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("rack", "601_74");
                    put("fett", "5_91");
                    put("rifle", "5_179");
                    put("stormtrooper", "1_194");
                    put("saber", "1_324");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void BlasterRackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rack").getBlueprint();

        assertEquals("Blaster Rack", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BlasterRackDeploysOnTable() {
        var scn = GetScenario();
        var rack = scn.GetDSCard("rack");
        scn.StartGame();
        scn.MoveCardsToDSHand(rack);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(rack);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, rack);
    }

    private VirtualTableScenario DeployWithRack(String character) {
        var scn = GetScenario();
        var rack = scn.GetDSCard("rack");
        var rifle = scn.GetDSCard("rifle");
        var saber = scn.GetDSCard("saber");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(rack);
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(9);
        scn.MoveCardsToTopOfDSReserveDeck(rifle, saber);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(site);
        scn.PassResponses("Force - Optional");
        scn.LSPass();
        return scn;
    }

    @Test
    public void BlasterRackDeploysMatchingWeaponOnUniqueCharacterJustDeployed() {
        var scn = DeployWithRack("fett");
        var rack = scn.GetDSCard("rack");
        var fett = scn.GetDSCard("fett");
        var rifle = scn.GetDSCard("rifle");
        scn.DSUseCardAction(rack, "Deploy matching weapon");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(rifle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(fett, rifle));
    }

    @Test
    public void BlasterRackDoesNotRespondToNonUniqueCharacter() {
        var scn = DeployWithRack("stormtrooper");
        var rack = scn.GetDSCard("rack");
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(rack));
    }
}
