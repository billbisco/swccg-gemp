package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

public class Card_1116_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("luke", "1_19");
            put("trooper", "1_28");
            put("leia", "1_17");
        }}, new HashMap<>() {{
            put("vader", "1_168");
            put("stunning", "2_140");
            put("barrier", "1_249");
            put("cantina", "1_290");
        }}, 20, 20, StartingSetup.LSStartingLocation("1116_30"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantNightClubStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSStartingLocation().getBlueprint();
        assertEquals("Coruscant: Night Club", bp.getTitle());
        assertEquals("Coruscant", bp.getSystemName());
        assertFalse(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        assertEquals(CardSubtype.SITE, bp.getCardSubtype());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.INTERIOR_SITE, Icon.PLANET, Icon.EPISODE_I,
                Icon.LIGHT_FORCE, Icon.DARK_FORCE)));
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
        scn.StartGame();
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSStartingLocation()));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSStartingLocation()));
    }

    @Test
    public void CoruscantNightClubReducesDefenseValueOfBothPlayersCharactersOnlyWhileHere() {
        var scn = GetScenario();
        scn.StartGame();
        var club = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        int lukeDefense = scn.GetDefense(luke);
        int vaderDefense = scn.GetDefense(vader);

        scn.MoveCardsToLocation(club, luke, vader);
        assertEquals(lukeDefense - 1, scn.GetDefense(luke));
        assertEquals(vaderDefense - 1, scn.GetDefense(vader));

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        assertEquals(lukeDefense, scn.GetDefense(luke));
        assertEquals(vaderDefense, scn.GetDefense(vader));
    }

    /** Dark plays Stunning Leader against a battle at the given interior site. */
    private void PlayStunningLeader(VirtualTableScenario scn, PhysicalCardImpl site) {
        var stunning = scn.GetDSCard("stunning");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(stunning);
        scn.EnsureDSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        assertTrue(scn.DSCardPlayAvailable(stunning));
        scn.DSPlayCard(stunning);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(stunning));
    }

    @Test
    public void CoruscantNightClubCharactersOfBothPlayersMayNotBeExcludedFromBattle() {
        var scn = GetScenario();
        scn.StartGame();
        PlayStunningLeader(scn, scn.GetLSStartingLocation());
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
    }

    @Test
    public void CoruscantNightClubDoesNotStopExclusionAtAnotherInteriorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        PlayStunningLeader(scn, scn.GetDSCard("cantina"));
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
    }

    /** Light deploys Luke to the site, Dark plays Imperial Barrier on Luke, then Light battles there with Leia. */
    private VirtualTableScenario BattleAfterBarrier(boolean atClub) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        var site = atClub ? scn.GetLSStartingLocation() : scn.GetDSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var barrier = scn.GetDSCard("barrier");
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToDSHand(barrier);
        scn.EnsureDSForcePile(2);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
        scn.PassCardPlayResponses();
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(barrier));
        scn.DSPlayCard(barrier);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(barrier));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void CoruscantNightClubCharacterAffectedByImperialBarrierStillParticipatesInBattle() {
        var scn = BattleAfterBarrier(true);
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("luke"), scn.GetLSCard("leia")));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void CoruscantNightClubDoesNotHelpBarrieredCharacterAtAnotherSite() {
        var scn = BattleAfterBarrier(false);
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("leia")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }
}
