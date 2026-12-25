package com.gempukku.swccgo.cards.set601.light;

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
public class Card_601_217_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_217"); // Rex
                    put("cody", "200_6"); // Cody
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void CaptainRex501stLegionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Captain Rex, 501st Legion", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_9);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CLONE_TROOPER);
            add(Keyword.CAPTAIN);
        }});
        assertEquals(4, card.getArmor(), scn.epsilon);
    }

    private int GetForceUsedToDeployCody(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cody"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("cody"), here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CaptainRex501stLegionYourClonesDeployForOneLessHere() {
        assertEquals(3 - 1, GetForceUsedToDeployCody(true));
        assertEquals(3, GetForceUsedToDeployCody(false));
    }

    private int GetBattleDestinyCount(boolean episodeOneSite) {
        var scn = GetScenario();
        scn.StartGame();
        var site = episodeOneSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void CaptainRex501stLegionAddsOneBattleDestinyAtEpisodeOneBattlegroundSite() {
        int count = GetBattleDestinyCount(false);
        assertEquals(count + 1, GetBattleDestinyCount(true));
    }

    private VirtualTableScenario GetFired(int destiny1, int destiny2) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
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
    public void CaptainRex501stLegionTwinBlastersHitAndSubtractThreeFromForfeitIfTotalDestinyMinusTwoIsMoreThanDefenseValue() {
        var scn = GetFired(5, 4);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(8 - 3, scn.GetForfeit(scn.GetDSCard("vader")));
        scn = GetFired(5, 3);
        assertFalse(scn.GetDSCard("vader").isHit());
    }
}
