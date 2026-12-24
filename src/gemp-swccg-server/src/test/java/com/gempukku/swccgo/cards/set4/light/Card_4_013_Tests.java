package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_4_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pfg", "4_13");
                    put("rebel", "1_28");
                    put("jawa", "1_12");
                    put("rifle", "1_153");
                    put("pistol", "1_152");
                    put("r2", "2_14");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("droid", "2_99");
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
    public void PortableFusionGeneratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pfg").getBlueprint();

        assertEquals("Portable Fusion Generator", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FUSION_GENERATOR);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void PortableFusionGeneratorDeploysOnWarriorOnly() {
        var scn = GetScenario();
        var pfg = scn.GetLSCard("pfg");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToLSHand(pfg);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rebel, scn.GetLSCard("jawa"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(pfg);
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rebel, pfg));
    }

    /** The Rebel Trooper with the generator fires the weapon at a Stormtrooper of ability 1. */
    private boolean HitsWith(String weapon, int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(site, rebel, trooper);
        scn.AttachCardsTo(rebel, scn.GetLSCard("pfg"), scn.GetLSCard(weapon));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        return trooper.isHit();
    }

    @Test
    public void PortableFusionGeneratorAddsOneToDestinyDrawsOfBlasterRifle() {
        //test1: the Blaster Rifle hits if destiny + 1 > 1; 0 + 1 + 1 does
        //test2: the Blaster hits if destiny > 1 and gets nothing
        assertTrue(HitsWith("rifle", 0)); //test1
        assertFalse(HitsWith("pistol", 1)); //test2
        assertTrue(HitsWith("pistol", 2));
    }

    @Test
    public void PortableFusionGeneratorMayAddOneToPowerOfOneDroidPresent() {
        var scn = GetScenario();
        //test1: either player's droid may be chosen, no other character
        //test2: the bonus ends when the generator is no longer with that droid
        var site = scn.GetDSStartingLocation();
        var pfg = scn.GetLSCard("pfg");
        var r2 = scn.GetLSCard("r2");
        var droid = scn.GetDSCard("droid");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToLocation(site, rebel, r2, droid);
        scn.AttachCardsTo(rebel, pfg);
        int power = scn.GetPower(r2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(pfg, "power");
        assertTrue(scn.LSHasCardChoicesAvailable(r2, droid)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        scn.LSChooseCard(r2);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(r2));
        scn.SkipToPhase(Phase.MOVE);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(r2)); //test2
    }
}
