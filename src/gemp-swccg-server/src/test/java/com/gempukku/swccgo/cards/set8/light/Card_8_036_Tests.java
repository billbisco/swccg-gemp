package com.gempukku.swccgo.cards.set8.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Commando Training */
public class Card_8_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_36"); // Commando Training
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("trooper3", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("blaster2", "1_152"); // Blaster
                    put("blaster3", "1_152"); // Blaster
                    put("unique", "1_17"); // Leia Organa
                    put("strong", "1_21"); // Obi-Wan Kenobi
                    put("alien", "1_30"); // Shistavanen Wolfman
                    put("uniqueBlaster", "1_156"); // Leia's Sporting Blaster
                    put("saber", "1_155"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("target", "1_164"); // Admiral Motti
                    put("theirBlaster", "1_317"); // Imperial Blaster
                    put("alter", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CommandoTrainingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Commando Training", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Effect is on your side of table. */
    private VirtualTableScenario GetEffectOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void CommandoTrainingDeploysOnYourSideOfTableForFree() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, card);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void CommandoTrainingAddsTwoToForfeitOfNonUniqueRebelArmedWithNonUniqueBlaster() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"), scn.GetLSCard("trooper2"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        assertEquals(2 + 2, scn.GetForfeit(scn.GetLSCard("trooper")));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("trooper2")));
    }

    @Test
    public void CommandoTrainingDoesNotAddToForfeitOfUniqueRebel() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("unique"));
        scn.AttachCardsTo(scn.GetLSCard("unique"), scn.GetLSCard("blaster"));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("unique")));
    }

    @Test
    public void CommandoTrainingDoesNotAddToForfeitOfNonUniqueAlien() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("alien"));
        scn.AttachCardsTo(scn.GetLSCard("alien"), scn.GetLSCard("blaster"));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("alien")));
    }

    @Test
    public void CommandoTrainingDoesNotAddToForfeitOfRebelArmedWithUniqueBlasterOrLightsaber() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"), scn.GetLSCard("trooper2"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("uniqueBlaster"));
        scn.AttachCardsTo(scn.GetLSCard("trooper2"), scn.GetLSCard("saber"));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("trooper")));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("trooper2")));
    }

    /** Your trooper fires the non-unique blaster in battle at a character of defense value 3, drawing destiny 3. */
    private boolean IsTargetHit(boolean withEffect, String shooter) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var target = scn.GetDSCard("target");
        scn.StartGame();
        if (withEffect)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetLSCard("strong"), target);
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("blaster"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(3, scn.GetDefense(target));
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return target.isHit();
    }

    @Test
    public void CommandoTrainingAddsOneToTotalWeaponDestinyOfNonUniqueRebelArmedWithNonUniqueBlaster() {
        assertFalse(IsTargetHit(false, "trooper"));
        assertTrue(IsTargetHit(true, "trooper"));
    }

    @Test
    public void CommandoTrainingDoesNotAddToTotalWeaponDestinyOfUniqueRebel() {
        assertFalse(IsTargetHit(true, "unique"));
    }

    /** Your total battle destiny with one battle destiny of 2 drawn, with the given number of armed troopers in battle and one more armed trooper at another site. */
    private int GetTotalBattleDestiny(int armedTroopers) {
        var scn = GetEffectOnTable();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("strong"), scn.GetDSCard("target"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper3"));
        scn.AttachCardsTo(scn.GetLSCard("trooper3"), scn.GetLSCard("blaster3"));
        if (armedTroopers > 0) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"));
            scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        }
        if (armedTroopers > 1) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("trooper2"));
            scn.AttachCardsTo(scn.GetLSCard("trooper2"), scn.GetLSCard("blaster2"));
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(2);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void CommandoTrainingAddsOneToTotalBattleDestinyForEachArmedRebelInBattle() {
        assertEquals(2, GetTotalBattleDestiny(0));
        assertEquals(2 + 1, GetTotalBattleDestiny(1));
        assertEquals(2 + 2, GetTotalBattleDestiny(2));
    }

    /** The opponent holds Alter and has a character of ability 3 on table; may the Effect be targeted? */
    private boolean AlterMayTargetEffect(boolean yourBlaster, boolean opponentsBlaster) {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("target"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("alien"));
        scn.AttachCardsTo(scn.GetLSCard("alien"), scn.GetLSCard(yourBlaster ? "blaster" : "uniqueBlaster"));
        if (opponentsBlaster)
            scn.AttachCardsTo(scn.GetDSCard("target"), scn.GetDSCard("theirBlaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("alter"));
    }

    @Test
    public void CommandoTrainingIsImmuneToAlterOnlyWhileYourNonUniqueBlasterIsOnTable() {
        assertTrue(AlterMayTargetEffect(false, false));
        assertTrue(AlterMayTargetEffect(false, true));
        assertFalse(AlterMayTargetEffect(true, false));
    }
}
