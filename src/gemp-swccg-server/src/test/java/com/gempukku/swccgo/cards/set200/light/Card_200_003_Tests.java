package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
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

/** Captain Rex, 501st Legion */
public class Card_200_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_3"); // Captain Rex, 501st Legion
                    put("cody", "200_6"); // Commander Cody
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("mos", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaptainRex501stLegionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Captain Rex, 501st Legion", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.CLONE_ARMY);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CLONE_TROOPER);
            add(Keyword.CAPTAIN);
        }});
    }

    private int GetForceToDeployCody(boolean withRex) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cody"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        var site = withRex ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.LSDeployCard(scn.GetLSCard("cody"));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CaptainRex501stLegionMakesYourClonesDeployForOneLessHere() {
        assertEquals(3 - 1, GetForceToDeployCody(true));
        assertEquals(3, GetForceToDeployCody(false));
    }

    private int GetDraws(boolean episodeOne) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        var site = episodeOne ? scn.GetDSStartingLocation() : scn.GetDSCard("mos");
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void CaptainRex501stLegionAddsBattleDestinyAtEpisodeOneBattlegroundSite() {
        assertEquals(2, GetDraws(true));
        assertEquals(1, GetDraws(false));
    }

    private VirtualTableScenario GetShotAtVader(int destiny1, int destiny2) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny1);
        scn.PrepareLSDestiny(destiny2);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void CaptainRex501stLegionPermanentWeaponHitsAndReducesForfeitByThree() {
        var scn = GetShotAtVader(5, 4);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(8 - 3, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void CaptainRex501stLegionPermanentWeaponMissesWhenTotalMinusTwoEqualsDefenseValue() {
        var scn = GetShotAtVader(4, 4);
        assertFalse(scn.GetDSCard("vader").isHit());
    }
}
