package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_3_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("generator", "3_96");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("probe", "3_90");
                    put("probe2", "3_90");
                    put("rifle", "1_312");
                    put("blaster", "1_317");
                    put("bib", "6_98");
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
        var card = scn.GetDSCard("generator").getBlueprint();

        assertEquals("Portable Fusion Generator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FUSION_GENERATOR);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private static final String ADD = "Add 1 to droid's power";
    private static final String STOP = "Stop adding 1";

    @Test
    public void PortableFusionGeneratorDeploysOnYourWarrior() {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("generator"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("probe"), scn.GetDSCard("bib"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("generator"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("probe"), scn.GetDSCard("bib"), scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("generator")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** Whether a trooper hits Luke with the weapon when drawing the given destiny. */
    private boolean hitsLuke(String weapon, String generatorBearer, int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard(weapon));
        scn.AttachCardsTo(scn.GetDSCard(generatorBearer), scn.GetDSCard("generator"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard(weapon));
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void PortableFusionGeneratorAddsOneToWeaponDestinyOfBlasterRifleFiredByItsWarrior() {
        //Luke's defense value is 4; the rifle itself adds 1
        assertTrue(hitsLuke("rifle", "trooper", 3));
        assertFalse(hitsLuke("rifle", "trooper", 2));
        assertFalse(hitsLuke("rifle", "trooper2", 3));
    }

    @Test
    public void PortableFusionGeneratorDoesNotAddToWeaponDestinyOfOtherBlasters() {
        assertFalse(hitsLuke("blaster", "trooper", 4));
        assertTrue(hitsLuke("blaster", "trooper", 5));
    }

    @Test
    public void PortableFusionGeneratorMayAddOneToPowerOfOneDroidPresent() {
        var scn = GetScenario();
        var generator = scn.GetDSCard("generator");
        var probe = scn.GetDSCard("probe");
        var probe2 = scn.GetDSCard("probe2");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), probe, probe2);
        scn.AttachCardsTo(scn.GetDSCard("trooper"), generator);
        int power = scn.GetPower(probe);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(generator, ADD);
        assertTrue(scn.DSHasCardChoicesAvailable(probe, probe2));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(probe);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(probe));
        assertEquals(power, scn.GetPower(probe2));

        //only one droid at a time
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(generator, ADD));
        scn.DSUseCardAction(generator, STOP);
        scn.PassAllResponses();
        assertEquals(power, scn.GetPower(probe));
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(generator, ADD));
    }

    @Test
    public void PortableFusionGeneratorStopsAddingPowerWhenDroidIsNoLongerPresent() {
        var scn = GetScenario();
        var generator = scn.GetDSCard("generator");
        var probe = scn.GetDSCard("probe");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), probe);
        scn.AttachCardsTo(scn.GetDSCard("trooper"), generator);
        int power = scn.GetPower(probe);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(generator, ADD);
        scn.DSChooseCard(probe);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(probe));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), probe);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(power, scn.GetPower(probe));
    }
}
