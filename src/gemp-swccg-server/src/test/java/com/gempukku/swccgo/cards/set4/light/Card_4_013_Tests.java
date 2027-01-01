package com.gempukku.swccgo.cards.set4.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Portable Fusion Generator */
public class Card_4_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rifle", "1_153"); // Blaster Rifle
                    put("blaster", "1_152"); // Blaster
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                    put("threepio2", "3_12"); // K-3PO (Kay-Threepio)
                    put("card", "4_13"); // Portable Fusion Generator
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PortableFusionGeneratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Portable Fusion Generator", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.FUSION_GENERATOR);
        }});
    }

    /** A device may deploy on an opponent's character only if it says so (Players Committee Advanced Rulebook, "Weapons - deploying and carrying"). */
    @Test
    public void PortableFusionGeneratorDeploysOnYourWarriorOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("threepio"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("threepio"), scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
    }

    /** Luke with a Blaster Rifle or a Blaster shoots at Admiral Motti (defense value 3) with this total destiny. */
    private boolean IsMottiHit(String weapon, boolean withGenerator, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard(weapon));
        if (withGenerator)
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(5);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard(weapon));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        return scn.GetDSCard("motti").isHit();
    }

    @Test
    public void PortableFusionGeneratorAddsOneToWeaponDestinyOfABlasterRifleOnly() {
        int needed = 0;
        while (!IsMottiHit("rifle", false, needed))
            ++needed;
        assertTrue(IsMottiHit("rifle", true, needed - 1));
        assertFalse(IsMottiHit("rifle", true, needed - 2));
        int pistol = 0;
        while (!IsMottiHit("blaster", false, pistol))
            ++pistol;
        assertFalse(IsMottiHit("blaster", true, pistol - 1));
    }

    @Test
    public void PortableFusionGeneratorAddsOneToThePowerOfOneDroidPresent() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var droid = scn.GetLSCard("threepio");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), droid, scn.GetLSCard("threepio2"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(droid), other = scn.GetPower(scn.GetLSCard("threepio2"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add 1 to droid's power");
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(droid));
        assertEquals(other, scn.GetPower(scn.GetLSCard("threepio2")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Add 1 to droid's power"));

        // No longer present: the bonus ends
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), droid);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(power, scn.GetPower(droid));
    }
}
