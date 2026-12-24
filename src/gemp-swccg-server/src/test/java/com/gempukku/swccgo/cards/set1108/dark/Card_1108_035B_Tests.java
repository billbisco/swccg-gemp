package com.gempukku.swccgo.cards.set1108.dark;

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

public class Card_1108_035B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("disarmed", "1_48");
                    put("lsblaster", "1_152");
                    put("kabe", "1_14");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("hermi", "1108_35");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("saber", "1_314");
                    put("vader", "1_168");
                    put("destroyer", "12_104");
                    put("palace", "6_162");
                }},
                10, 10,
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
    public void HermiOdleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hermi").getBlueprint();
        assertEquals("Hermi Odle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** A stormtrooper with an Imperial Blaster faces Kabe at Dark Side's Tatooine site; Hermi Odle somewhere. */
    private VirtualTableScenario Armed(String hermiAt) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("palace"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("kabe"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        if (hermiAt.equals("related")) {
            scn.MoveCardsToLocation(scn.GetDSCard("palace"), scn.GetDSCard("hermi"));
        }
        if (hermiAt.equals("unrelated")) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("hermi"));
        }
        return scn;
    }

    @Test
    public void HermiOdleProtectsWeaponsAtRelatedSitesFromBeingStolen() {
        var scn = Armed("related");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kabe")));
    }

    @Test
    public void HermiOdleDoesNotProtectWeaponsAtUnrelatedSites() {
        var scn = Armed("unrelated");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("kabe")));
    }

    private boolean DisarmedPlayable(String hermiAt) {
        var scn = Armed(hermiAt);
        scn.MoveCardsToLSHand(scn.GetLSCard("disarmed"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lsblaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        return scn.LSCardPlayAvailable(scn.GetLSCard("disarmed"));
    }

    @Test
    public void HermiOdleKeepsCharactersAtRelatedSitesFromBeingDisarmed() {
        assertFalse(DisarmedPlayable("related"));
        assertTrue(DisarmedPlayable("unrelated"));
    }

    /** Fires the weapon at Luke with the given destiny on each draw and reports whether he is hit. */
    private boolean Hits(String shooter, String weapon, int draws, int... destinies) {
        var scn = Armed("unrelated");
        var site = scn.GetDSStartingLocation();
        if (!shooter.equals("trooper")) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(shooter));
        }
        if (weapon.equals("saber")) {
            scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard(weapon));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        for (int destiny : destinies) {
            scn.PrepareDSDestiny(destiny);
        }
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassWeaponFireWithDestinyDraw(draws);
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void HermiOdleAddsTwoToYourCharacterWeaponDestinyAnywhere() {
        // Imperial Blaster hits if destiny > defense value; Luke's is 4 (Hermi Odle is at an unrelated site)
        assertFalse(Hits("trooper", "blaster", 1, 2));
        assertTrue(Hits("trooper", "blaster", 1, 3));
    }

    @Test
    public void HermiOdleDoesNotAddToLightsabers() {
        assertFalse(Hits("vader", "saber", 2, 2, 2));
    }

    @Test
    public void HermiOdleDoesNotAddToPermanentWeapons() {
        assertFalse(Hits("destroyer", "destroyer", 1, 3));
    }
}
