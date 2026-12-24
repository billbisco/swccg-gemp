package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_174_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("canyon", "7_130");
                    put("desert", "6_85");
                    put("toschest", "7_133");
                }},
                new HashMap<>() {{
                    put("card", "4_174");
                    put("lom", "4_91");
                    put("trooper", "1_194");
                    put("ozzel", "3_82");
                    put("scope", "1_199");
                }},
                60, 60,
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
    public void FourLomsConcussionRifleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("4-LOM's Concussion Rifle", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RIFLE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona._4LOMS_CONCUSSION_RIFLE);
        }});
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void FourLomsConcussionRifleDeploysForFourOnWarriorAndFreeOnFourLom() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var lom = scn.GetDSCard("lom");
        var trooper = scn.GetDSCard("trooper");
        var ozzel = scn.GetDSCard("ozzel");
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(dsite, lom, trooper, ozzel);
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoicesAvailable(lom, trooper));
        assertFalse(scn.DSHasCardChoiceAvailable(ozzel));
        scn.DSChooseCard(lom);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(lom, card));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void FourLomsConcussionRifleDeploysForFourOnAnotherWarrior() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(dsite, trooper);
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, trooper);
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    private void fireInBattle(VirtualTableScenario scn, int distance, int destiny, boolean scope) {
        var canyon = scn.GetLSCard("canyon");
        var desert = scn.GetLSCard("desert");
        var toschest = scn.GetLSCard("toschest");
        var dsite = scn.GetDSStartingLocation();
        var lom = scn.GetDSCard("lom");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(toschest);
        var sites = new ArrayList<>(List.of(dsite, canyon, desert, toschest));
        sites.sort((a, b) -> a.getLocationZoneIndex() - b.getLocationZoneIndex());
        scn.MoveCardsToLocation(sites.get(0), lom);
        scn.MoveCardsToLocation(sites.get(distance), luke, trooper);
        scn.AttachCardsTo(lom, card);
        if (scope) scn.AttachCardsTo(card, scn.GetDSCard("scope"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(sites.get(distance));
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(destiny);
    }

    @Test
    public void FourLomsConcussionRifleHitsAtSameSiteWhenDestinyIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");

        fireInBattle(scn, 0, 5, false); //Luke's defense value is 4
        scn.DSUseCardAction(card, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
    }

    @Test
    public void FourLomsConcussionRifleMissesTwoSitesAwayWhenDestinyMinusDistanceOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");

        fireInBattle(scn, 2, 6, false);
        scn.DSUseCardAction(card, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isHit());
    }

    @Test
    public void FourLomsConcussionRifleHitsTwoSitesAwayWithBlasterScopeAddingOne() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");

        fireInBattle(scn, 2, 6, true);
        scn.DSUseCardAction(card, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
    }

    @Test
    public void FourLomsConcussionRifleMayNotTargetThreeSitesAway() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        fireInBattle(scn, 3, 6, false);
        assertFalse(scn.DSCardActionAvailable(card, "Fire"));
    }
}
