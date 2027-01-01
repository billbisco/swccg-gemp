package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Naboo Celebration */
public class Card_14_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_34"); // Naboo Celebration
                    put("amidala", "14_25"); // Queen Amidala
                    put("nass", "14_5"); // Boss_Nass
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("plains", "12_79"); // Naboo: Battle Plains
                    put("gungan", "12_7"); // Gungan Warrior
                    put("security", "14_22"); // Officer Perosei
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("droid", "14_80"); // Infantry Battle Droid
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NabooCelebrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Naboo Celebration", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NabooCelebrationDeploysOnTableForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** The Force Dark uses to deploy a card to the target site while the Light Side character is at the character's site. */
    private int GetDeployCost(boolean withEffect, String character, String characterSite, String deployed, String targetSite) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard(characterSite), scn.GetLSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard(deployed));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(deployed), scn.GetLSCard(targetSite));
        assertAtLocation(scn.GetLSCard(targetSite), scn.GetDSCard(deployed));
        return force - scn.GetDSForcePileCount();
    }

    private int GetAddedDeployCost(String character, String characterSite, String deployed, String targetSite) {
        return GetDeployCost(true, character, characterSite, deployed, targetSite) - GetDeployCost(false, character, characterSite, deployed, targetSite);
    }

    @Test
    public void NabooCelebrationAddsTwoToDeployCostOfOpponentsCardWithAbilityWhereAmidalaIsAtTheedPalaceSite() {
        assertEquals(2, GetAddedDeployCost("amidala", "throne", "motti", "throne"));
        assertEquals(0, GetAddedDeployCost("amidala", "throne", "motti", "plains"));
        assertEquals(0, GetAddedDeployCost("amidala", "plains", "motti", "plains"));
    }

    @Test
    public void NabooCelebrationAddsTwoToDeployCostOfOpponentsCardWithAbilityWhereBossNassIsAtExteriorNabooSite() {
        assertEquals(2, GetAddedDeployCost("nass", "plains", "motti", "plains"));
        assertEquals(0, GetAddedDeployCost("nass", "throne", "motti", "throne"));
    }

    @Test
    public void NabooCelebrationDoesNotAddToDeployCostOfCardWithoutAbility() {
        assertEquals(0, GetAddedDeployCost("amidala", "throne", "droid", "throne"));
    }

    /** Light has drawn the given cards for battle destiny in a battle at the site. */
    private VirtualTableScenario GetBattleDestinyDrawn(boolean onNaboo, String... destinies) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        var site = onNaboo ? scn.GetLSCard("plains") : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetDSCard("motti"));
        scn.SkipToLSTurn(Phase.BATTLE);
        for (String name : destinies)
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(name));
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void NabooCelebrationMakesOpponentLoseOneForceWhenYouDrawGunganForBattleDestinyAtNabooSite() {
        var scn = GetBattleDestinyDrawn(true, "gungan");
        assertEquals(0, scn.GetDSLostPileCount());
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void NabooCelebrationMakesOpponentLoseOneForceWhenYouDrawRoyalNabooSecurityForBattleDestiny() {
        var scn = GetBattleDestinyDrawn(true, "security");
        scn.DSExpectDecision("Choose Force to lose");
    }

    @Test
    public void NabooCelebrationIgnoresOtherDestinyCardAndBattleThatIsNotAtNabooSite() {
        var scn = GetBattleDestinyDrawn(true, "amidala");
        assertEquals(0, scn.GetDSLostPileCount());
        scn = GetBattleDestinyDrawn(false, "gungan");
        assertEquals(0, scn.GetDSLostPileCount());
    }
}
