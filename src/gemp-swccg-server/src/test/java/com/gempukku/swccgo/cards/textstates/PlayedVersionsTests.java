package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.GoMissingEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Versions that real decklists name and that play differently from the card that stood in for them. */
public class PlayedVersionsTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    private static ModifiersQuerying query(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying();
    }

    private static boolean inUsedPile(PhysicalCardImpl card) {
        return zone(card) == Zone.USED_PILE;
    }

    @Test
    public void EachVersionHasItsTextAndDates() {
        String[][] rows = {
                {"1102_42o", "Printed", "2003-02-04", "2006-12-04", "Deploy on table. Your characters present about to be lost during battle (before the damage segment) remain in play and must be forfeited (for 0) at end of battle. Characters of ability < 5 are immune to Goo Nee Tay. [Immune to Alter]"},
                {"1102_12o", "Printed", "2003-02-04", "2006-12-04", "Deploy on table. Your characters present about to be lost during battle (before the damage segment) remain in play and must be forfeited for 0 at end of battle. Non-Jedi characters without weapons are immune to Bad Feeling Have I. [Immune to Alter]"},
                {"1102_46o", "Printed", "2003-02-04", "2006-12-04", "Deploy on table. Once per game target a system. At related sites, \"nighttime conditions\" are in effect and spies deploy -2. You may not play Dark Hours. (Immune to Alter.)"},
                {"1102_32o1", "PC-E1", "2003-01-27", "2006-12-04", "Deploy on Death Star. (Limit one per Death Star) During your control phase, opponent loses 2 Force for each battleground system you control with a Star Destroyer (within 2 parsecs of your Death Star)."},
                {"1101_8o", "Printed", "2002-03-05", "2006-12-04", "May add 1 pilot. During your deploy phase, may take one Pride Of The Empire into hand from Reserve Deck; reshuffle. Organized Attack and All Wings Report In may not be played. Immune to attrition < 5 while DS-61-2 piloting."},
                {"1103_34o", "Printed", "2003-02-04", "2006-12-04", "Deploy on table. Once during opponent's move phase, you may use 3 Force to look at opponent's hand or place a Political Effect (and all cards on it) in owner's Used Pile. Opponent may not place cards in your Used Pile while you have fewer than 13 cards in hand. [Immune to Alter]"},
                {"1103_20o", "Printed", "2003-02-04", "2006-12-04", "Deploy on table. Once during opponent's move phase, you may use 3 Force to look at opponent's hand or place a Political Effect (and all cards on it) in owner's Used Pile. Opponent may not place cards in your Used Pile while you have fewer than 13 cards in hand. [Immune to Alter]"},
                {"1103_38o", "Printed", "2003-02-04", "2006-12-04", "Deploy on table. Once per turn, may [upload] Greedo, Hem Dazon, Dannik Jerriko, Beedo, or Reegesk. During your deploy phase you may [download] one docking bay. While Emperor of destiny > 5 not on table, Black Sun agents are forfeit +2 and defense value +1. [Immune to Alter]"},
                {"1103_32o", "Printed", "2003-02-04", "2006-12-04", "Once per battle, may target opponent's smuggler present at same site. Target's game text is canceled for remainder of turn. Once during your control phase, may [upload] Oo-ta Goo-ta, Solo?."},
                {"1103_33o", "Printed", "2003-02-04", "2006-12-04", "Once during your deploy phase, may place 1 card from hand face down under Hem. Your total battle destiny here is +1 for each card under Hem. If Hem lost or missing, place cards underneath him in Used Pile. During your control phase, may place all cards underneath Hem in Used Pile."},
                {"1106_46o1", "PC-E1", "2004-01-12", "2006-12-04", "Never deploys or moves to a site opponent occupies (except the Senate). Once per turn, may lose 1 Force to target a character present at same site (free if in a battle): character is defense value -4 until end of turn. OR Draw destiny. If destiny +1 > defense value, character lost. At opponent's Senate, politics = 4 and game text may not be canceled."},
                {"1107_11o2", "PC-E2", "2007-11-19", "2009-10-02", "Deploy on table. While you control Clak'dor VII, your musicians are power and forfeit +2. During your control phase, may retrieve 1 Force for each battleground site you control with a musician. May [download] one Clak'dor VII, Neb Dulo, or a musician. [Immune to Alter]"},
                {"1108_6o1", "PC-E1", "2008-08-15", "2009-10-02", "USED: Cancel an attempt to target a droid. LOST: If a battle was just initiated at a site, lose 1 Force and place your droid there out of play to cancel all opponent's weapon and battle destiny draws during this battle."},
                {"1108_28o", "Printed", "2004-11-24", "2006-12-04", "[Pilot] 3, 4: Slave I. If a battle was just initiated at same site, may target one opposing character present. Draw destiny. If destiny +2 > ability, target captured. May 'fly' (landspeed = 3). Immune to attrition < 3 (< 5 if with Han or Jabba)."},
                {"1108_26o1", "PC-E1", "2005-11-09", "2006-12-04", "Deploy on table. Your bounty hunter present may capture a just forfeited character. Once per turn, may [upload] Bounty, which may deploy on captives at non-prison sites. Whenever you collect a bounty, may take one retrieved card into hand; place bounty Effect out of play. Double Back is a Used Interrupt. [Immune to Alter]"},
                {"1109_11o1", "PC-E1", "2005-11-09", "2006-12-04", "Deploy on Han or Back Door. Immediately draw two cards from Reserve Deck. Rebels are defense value +2 and are immune to attrition < 4. Imperials deploy +1 here. May place Effect in Lost Pile to cancel the targeting of a character weapon."},
                {"1109_4o", "Printed", "2005-05-01", "2006-12-04", "USED: Cancel an attempt to target a Corellian (or starship piloted by a Corellian) with a weapon. LOST: Take a just lost Corellian (or character of ability < 4) into hand."},
                {"1109_26o", "Printed", "2005-05-01", "2006-12-04", "Deploy on table. While you control more battlegrounds than opponent, if you just lost Force to a Force drain, once per turn you may retrieve (for free, and may not be canceled) X Force, where X is the total bonus associated with that Force drain."},
                {"1109_27o", "Printed", "2005-05-01", "2006-12-04", "Deploy on table. During your deploy phase you may reveal one unique (•) Imperial pilot of ability < 3 from hand to take any Speeder Bike or AT-ST from Reserve Deck (or vice versa) and deploy both simultaneously. Piloted AT-STs or Speeder Bikes are power and forfeit +1. [Immune to Alter]"},
                {"1109_41o", "Printed", "2005-05-01", "2006-12-04", "Once per game, when at a battleground site, may add X to a Force drain (this Force drain may not be modified or canceled), where X = the number of unique (•) Stormtroopers at battleground sites."},
                {"1110_5o", "Printed", "2005-07-17", "2006-12-04", "[Pilot] 3. Adds one battle destiny if with Biggs or piloting a T-16. While piloting a T-16 alone at Beggar's Canyon, to draw a card from Force pile or retrieve a Force, opponent must first use 1 Force. Once per game [download] any T-16 here. Immune to attrition < 3."},
                {"201_32o", "Printed", "2014-09-25", "2015-12-16", "Deploy on table. If your character in battle is about to be lost before the damage segment, it is instead lost at end of battle (if forfeited, forfeit for 0). [Immune to Alter]"},
        };
        for (String[] row : rows) {
            var card = info(row[0], row[1], LocalDate.parse(row[2]), row[4]);
            assertEquals(row[0], LocalDate.parse(row[3]), card.getTextState().supersededOn());
        }
    }

    // ---- Molator (V), K'lor'slug (V)

    /** A battle at Tatooine in which the owner's character is made lost in the weapons segment. */
    private static VirtualTableScenario madeLost(String effect, boolean light, boolean aboard) {
        var scn = light
                ? scenario("L:effect=" + effect, "L:luke=1_19", "L:han=1_11", "L:speeder=1_151", "L:oldben=1_100", "D:vader=1_168", "D:trooper=1_194")
                : scenario("D:effect=" + effect, "L:luke=1_19", "L:han=1_11", "D:vader=1_168", "D:trooper=1_194", "D:walker=8_171");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (light) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
            scn.MoveCardsToLSHand(scn.GetLSCard("oldben"));
            scn.EnsureLSForcePile(3);
        }
        else scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        var character = light ? scn.GetLSCard("luke") : scn.GetDSCard("trooper");
        if (aboard) {
            var vehicle = light ? scn.GetLSCard("speeder") : scn.GetDSCard("walker");
            scn.MoveCardsToLocation(site, vehicle);
            if (light) scn.BoardAsPilot(vehicle, character);
            else scn.BoardAsPilot(vehicle, character);
        }
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        var cause = new TopLevelGameTextAction(scn.GetDSCard("vader"), DS, scn.GetDSCard("vader").getCardId());
        cause.appendEffect(new LoseCardFromTableEffect(cause, character));
        scn.carryOutEffectInPhaseActionByPlayer(DS, cause);
        stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions() || !scn.IsActiveBattle());
        return scn;
    }

    @Test
    public void MolatorAndKlorslugFirstSlipsKeepACharacterPresentAndForfeitTheCardAtEndOfBattle() {
        for (String id : new String[]{"1102_12o", "1102_42o"}) {
            boolean light = id.equals("1102_12o");
            var scn = madeLost(id, light, false);
            var character = light ? scn.GetLSCard("luke") : scn.GetDSCard("trooper");
            assertTrue(id, character.getZone().isInPlay());
            boolean[] oldBen = new boolean[1];
            stepUntil(scn, () -> {
                oldBen[0] |= light && scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(scn.GetLSCard("oldben"));
                return zone(character) == Zone.LOST_PILE;
            });
            assertFalse(id, scn.AwaitingLSWeaponsSegmentActions());
            // Old Ben answers a character "just forfeited", not one just lost
            stepUntil(scn, () -> {
                oldBen[0] |= light && scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(scn.GetLSCard("oldben"));
                return !light || oldBen[0] || !scn.IsActiveBattle() && scn.AwaitingLSBattlePhaseActions();
            });
            assertEquals(id, light, oldBen[0]);
        }
    }

    @Test
    public void MolatorAndKlorslugFirstSlipsDoNotKeepACharacterWhoIsNotPresent() {
        for (String id : new String[]{"1102_12o", "1102_12", "1102_42o", "1102_42"}) {
            boolean light = id.startsWith("1102_12");
            var scn = madeLost(id, light, true);
            var character = light ? scn.GetLSCard("luke") : scn.GetDSCard("trooper");
            assertEquals(id, !id.endsWith("o"), character.getZone().isInPlay());
        }
    }

    // ---- Ng'ok War Beast

    @Test
    public void NgokWarBeastFirstPrintingSavesACharacterButNotAVehicle() {
        for (String id : new String[]{"201_32o", "201_32"}) {
            for (String lost : new String[]{"trooper", "walker"}) {
                var scn = scenario("D:effect=" + id, "L:luke=1_19", "D:vader=1_168", "D:trooper=1_194", "D:walker=8_171");
                var site = scn.GetDSStartingLocation();
                scn.StartGame();
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
                scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetDSCard("walker"));
                scn.DSStartBattleAndSkipToWeaponsSegment(site);
                var cause = new TopLevelGameTextAction(scn.GetDSCard("vader"), DS, scn.GetDSCard("vader").getCardId());
                cause.appendEffect(new LoseCardFromTableEffect(cause, scn.GetDSCard(lost)));
                scn.carryOutEffectInPhaseActionByPlayer(DS, cause);
                stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
                assertEquals(id + " " + lost, lost.equals("trooper") || !id.endsWith("o"), scn.GetDSCard(lost).getZone().isInPlay());
            }
        }
    }

    // ---- K'lor'slug (V): Bad Feeling Have I

    @Test
    public void KlorslugFirstSlipDoesNotProtectACharacterWithAPermanentWeaponOrAJediFromBadFeelingHaveI() {
        var scn = scenario("L:effect=1102_12o", "L:luke=1_19", "L:obiwan=1_21", "D:bfhi=4_116");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bfhi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("obiwan"));
        float[] before = costs(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        float[] after = costs(scn);
        assertTrue(after[0] < before[0]);
        assertEquals(before[1], after[1], 0);
        assertTrue(query(scn).isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Bad_Feeling_Have_I));
        assertFalse(query(scn).isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("obiwan"), Title.Bad_Feeling_Have_I));
    }

    private static float[] costs(VirtualTableScenario scn) {
        float[] costs = new float[2];
        int i = 0;
        for (String name : new String[]{"luke", "obiwan"})
            costs[i++] = query(scn).getDeployCost(scn.gameState(), scn.GetLSCard(name), scn.GetLSCard(name), scn.GetLSStartingLocation(), false, null, false, 0, null, false);
        return costs;
    }

    // ---- Sunsdown (V), Black 2 (V): "may not play" / "may not be played"

    @Test
    public void SunsdownFirstSlipKeepsYouFromPlayingDarkHoursButDoesNotCancelOneOnTable() {
        for (String id : new String[]{"1102_46o", "1102_46"}) {
            var scn = scenario("L:trooper=1_28", "D:hours=1_212", "D:hours2=1_212", "D:effect=" + id);
            var hours = scn.GetDSCard("hours");
            scn.StartGame();
            assertFalse(query(scn).isPlayingCardProhibited(scn.gameState(), scn.GetDSCard("hours2"), false));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            assertEquals(id, id.endsWith("o"), query(scn).isPlayingCardProhibited(scn.gameState(), scn.GetDSCard("hours2"), false));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
            scn.AttachCardsTo(scn.GetDSStartingLocation(), hours);
            hours.setWhileInPlayData(new WhileInPlayData(99f)); // the turn after which it is lost
            toPhase(scn, LS, Phase.CONTROL, 3);
            assertEquals(id, id.endsWith("o"), hours.getZone().isInPlay());
        }
    }

    @Test
    public void Black2FirstSlipStopsAllWingsReportInAndOrganizedAttackFromBeingPlayed() {
        for (String id : new String[]{"1101_8o", "1101_8"}) {
            var scn = scenario("L:wings=7_82", "L:organized=7_97", "L:xwing=1_146", "L:tatooine=1_127", "D:black2=" + id, "D:pilot=1_173");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("black2"));
            scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot"));
            scn.MoveCardsToLSHand(scn.GetLSCard("wings"));
            toPhase(scn, LS, Phase.CONTROL, 3);
            assertEquals(id, !id.endsWith("o"), scn.LSCardPlayAvailable(scn.GetLSCard("wings")));
            for (String name : new String[]{"wings", "organized"})
                assertEquals(id + " " + name, id.endsWith("o"), query(scn).isPlayingCardProhibited(scn.gameState(), scn.GetLSCard(name), false));
        }
    }

    // ---- Fear Will Keep Them In Line (V)

    @Test
    public void FearWillKeepThemInLine2003TextAllowsOneOnEachDeathStar() {
        for (String id : new String[]{"1102_32o1", "1102_32o"}) {
            for (boolean another : new boolean[]{false, true}) {
                var scn = scenario("D:fear=" + id, "D:fear2=" + id, "D:deathstar=2_143");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
                if (another) scn.AttachCardsTo(scn.GetDSCard("deathstar"), scn.GetDSCard("fear"));
                scn.MoveCardsToDSHand(scn.GetDSCard("fear2"));
                toPhase(scn, DS, Phase.DEPLOY, 6);
                assertEquals(id + " " + another, !another || id.equals("1102_32o"), scn.DSCardPlayAvailable(scn.GetDSCard("fear2")));
            }
        }
    }

    // ---- Hyperwave Scan (V), Scanner Techs (V)

    @Test
    public void HyperwaveScanAndScannerTechsFirstSlipsKeepOpponentFromPlacingAnyOfYourCardsInYourUsedPile() {
        for (String id : new String[]{"1103_34o", "1103_34", "1103_20o", "1103_20"}) {
            boolean dark = id.startsWith("1103_34");
            var scn = scenario((dark ? "D:" : "L:") + "effect=" + id, "L:luke=1_19", "D:vader=1_168");
            scn.StartGame();
            if (dark) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            else scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
            var yours = dark ? scn.GetDSCard("vader") : scn.GetLSCard("luke");
            var theirs = dark ? scn.GetLSCard("luke") : scn.GetDSCard("vader");
            String you = dark ? DS : LS, opponent = dark ? LS : DS;
            assertEquals(id, id.endsWith("o"), query(scn).mayNotBePlacedInUsedPile(scn.gameState(), yours, opponent));
            assertFalse(id, query(scn).mayNotBePlacedInUsedPile(scn.gameState(), yours, you));
            assertFalse(id, query(scn).mayNotBePlacedInUsedPile(scn.gameState(), theirs, opponent));
            if (dark) scn.MoveCardsToDSHand(scn.GetDSFillerRange(1, 13).toArray(new PhysicalCardImpl[0]));
            else scn.MoveCardsToLSHand(scn.GetLSFillerRange(1, 13));
            assertFalse(id, query(scn).mayNotBePlacedInUsedPile(scn.gameState(), yours, opponent));
        }
    }

    // ---- Ket Maliss (V)

    @Test
    public void KetMalissFirstSlipLooksForAnyEmperorOfDestinyOverFive() {
        String[][] emperors = {{"9_109", "true", "true"}, {"219_19", "true", "false"}, {"1106_46", "false", "false"}};
        for (String[] emperor : emperors) {
            for (String id : new String[]{"1103_38o", "1103_38"}) {
                var scn = scenario("D:ket=" + id, "D:xizor=10_45", "D:emperor=" + emperor[0]);
                var xizor = scn.GetDSCard("xizor");
                scn.StartGame();
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xizor);
                int forfeit = scn.GetForfeit(xizor);
                int defense = scn.GetDefense(xizor);
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ket"));
                assertEquals(forfeit + 2, scn.GetForfeit(xizor));
                assertEquals(defense + 1, scn.GetDefense(xizor));
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("emperor"));
                boolean lost = Boolean.parseBoolean(emperor[id.endsWith("o") ? 1 : 2]);
                assertEquals(id + " " + emperor[0], forfeit + (lost ? 0 : 2), scn.GetForfeit(xizor));
                assertEquals(id + " " + emperor[0], defense + (lost ? 0 : 1), scn.GetDefense(xizor));
            }
        }
    }

    // ---- Greedo (V)

    @Test
    public void GreedoFirstSlipTargetsOnlyAnOpponentsSmuggler() {
        for (String id : new String[]{"1103_32o", "1103_32"}) {
            var scn = scenario("L:han=1_11", "D:greedo=" + id, "D:tezeri=205_16");
            var greedo = scn.GetDSCard("greedo");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, greedo, scn.GetDSCard("tezeri"), scn.GetLSCard("han"));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.DSUseCardAction(greedo, "Cancel smuggler's game text");
            assertTrue(id, scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
            assertEquals(id, !id.endsWith("o"), scn.DSHasCardChoiceAvailable(scn.GetDSCard("tezeri")));
            scn.DSChooseCard(scn.GetLSCard("han"));
            stepUntil(scn, () -> query(scn).isGameTextCanceled(scn.gameState(), scn.GetLSCard("han")));
        }
    }

    // ---- Hem Dazon (V)

    @Test
    public void HemDazonFirstSlipCardsGoToUsedPileWhenHeIsLostOrMissing() {
        for (String id : new String[]{"1103_33o", "1103_33"}) {
            for (boolean missing : new boolean[]{false, true}) {
                var scn = scenario("D:hem=" + id, "D:card=1_194", "D:vader=1_168");
                var hem = scn.GetDSCard("hem");
                var card = scn.GetDSCard("card");
                scn.StartGame();
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hem, scn.GetDSCard("vader"));
                scn.MoveCardsToDSHand(card);
                toPhase(scn, DS, Phase.DEPLOY, 2);
                scn.DSUseCardAction(hem, "Stack");
                stepUntil(scn, () -> card.getStackedOn() == hem || scn.DSHasCardChoiceAvailable(card));
                if (card.getStackedOn() != hem) scn.DSChooseCard(card);
                again(scn, LS);
                scn.LSPass();
                var cause = new TopLevelGameTextAction(scn.GetDSCard("vader"), DS, scn.GetDSCard("vader").getCardId());
                cause.appendEffect(missing ? new GoMissingEffect(cause, hem) : new LoseCardFromTableEffect(cause, hem));
                scn.carryOutEffectInPhaseActionByPlayer(DS, cause);
                again(scn, LS); // passes every optional response
                assertEquals(id + " missing: " + missing, id.endsWith("o"), inUsedPile(card));
            }
        }
    }

    // ---- The Emperor (V)

    @Test
    public void TheEmperor2004TextNeverMovesToAnOccupiedSiteEvenWithHisGameTextCanceled() {
        for (String id : new String[]{"1106_46o1", "1106_46o"}) {
            for (boolean canceled : new boolean[]{false, true}) {
                var scn = scenario("L:luke=1_19", "D:emperor=" + id, "D:cantina=1_290");
                var emperor = scn.GetDSCard("emperor");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("cantina"));
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
                scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"));
                if (canceled) scn.game().getModifiersEnvironment().addUntilEndOfGameModifier(new CancelsGameTextModifier(scn.GetLSCard("luke"), Filters.sameCardId(emperor)));
                scn.SkipToDSTurn(Phase.CONTROL); // the game notices the cancellation
                assertEquals(canceled, query(scn).isGameTextCanceled(scn.gameState(), emperor));
                assertEquals(id + " canceled: " + canceled, !canceled || id.endsWith("o1"),
                        query(scn).mayNotMoveFromLocationToLocationUsingLandspeed(scn.gameState(), emperor, scn.GetDSStartingLocation(), scn.GetDSCard("cantina"), false));
            }
        }
    }

    // ---- Uh-oh! (V)

    @Test
    public void UhOhGalleryTextDeploysFromReserveDeckMoreThanOnceEachDeployPhase() {
        for (String id : new String[]{"1107_11o2", "1107_11"}) {
            var scn = scenario("L:effect=" + id, "L:droopy=6_11", "L:max=6_28");
            var effect = scn.GetLSCard("effect");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(effect);
            toPhase(scn, LS, Phase.DEPLOY, 12);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("droopy"), scn.GetLSCard("max"));
            assertTrue(offered(scn, LS, effect, "from Reserve Deck"));
            scn.LSUseCardAction(effect, "from Reserve Deck");
            stepUntil(scn, () -> selectable(scn, LS, scn.GetLSCard("droopy")));
            scn.LSChooseCard(scn.GetLSCard("droopy"));
            again(scn, DS);
            assertTrue(scn.GetLSCard("droopy").getZone().isInPlay());
            scn.DSPass();
            assertEquals(id, id.equals("1107_11o2"), offered(scn, LS, effect, "from Reserve Deck"));
        }
    }

    // ---- Don't Forget The Droids (V)

    @Test
    public void DontForgetTheDroids2008TextCancelsOpponentsDestinyDrawsButOpponentStillFires() {
        for (String id : new String[]{"1108_6o1", "1108_6"}) {
            var scn = scenario("L:droids=" + id, "L:c3po=1_5", "L:luke=1_19", "D:vader=1_168", "D:saber=1_324");
            var site = scn.GetLSStartingLocation();
            var saber = scn.GetDSCard("saber");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("c3po"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), saber);
            scn.MoveCardsToLSHand(scn.GetLSCard("droids"));
            toPhase(scn, DS, Phase.BATTLE, 4);
            scn.DSInitiateBattle(site);
            stepUntil(scn, () -> scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(scn.GetLSCard("droids"), "Place droid out of play"));
            scn.LSPlayCard(scn.GetLSCard("droids"), "Place droid out of play");
            scn.LSChooseCard(scn.GetLSCard("c3po"));
            stepUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions());
            assertEquals(Zone.OUT_OF_PLAY, zone(scn.GetLSCard("c3po")));
            assertEquals(id, id.endsWith("o1"), offered(scn, DS, saber, "Fire"));
            if (id.endsWith("o1")) {
                scn.PrepareDSDestiny(7);
                scn.DSUseCardAction(saber, "Fire");
                stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
                assertFalse(scn.GetLSCard("luke").isHit());
                assertTrue(scn.GetLSCard("luke").getZone().isInPlay());
            }
            stepUntil(scn, () -> scn.AwaitingLSBattleDamagePayment() || scn.AwaitingDSBattleDamagePayment() || !scn.IsActiveBattle());
            assertEquals(id, 0, scn.GetDSTotalDestiny());
        }
    }

    // ---- Boba Fett (V)

    @Test
    public void BobaFettFirstSlipCapturesWhenABattleWasJustInitiatedAndNotLater() {
        var scn = scenario("L:luke=1_19", "D:boba=1108_28o");
        var boba = scn.GetDSCard("boba");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, scn.GetLSCard("luke"));
        toPhase(scn, LS, Phase.BATTLE, 3);
        scn.LSInitiateBattle(site);
        stepUntil(scn, () -> offered(scn, DS, boba, "Capture"));
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(boba, "Capture");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        stepUntil(scn, () -> scn.DSDecisionAvailable("Choose option for capturing"));

        var later = scenario("L:luke=1_19", "D:boba=1108_28o");
        later.StartGame();
        later.MoveCardsToLocation(later.GetDSStartingLocation(), later.GetDSCard("boba"), later.GetLSCard("luke"));
        later.DSStartBattleAndSkipToWeaponsSegment(later.GetDSStartingLocation());
        assertFalse(offered(later, DS, later.GetDSCard("boba"), "Capture"));
    }

    // ---- All Wrapped Up (V)

    @Test
    public void AllWrappedUp2005TextTakesOnlyBountyAndStillPutsItOnCaptives() {
        var scn = scenario("L:luke=1_19", "D:wrapped=1108_26o1", "D:bounty=5_113", "D:bounty2=5_113", "D:tarkins=7_243", "D:boba=5_91");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("wrapped"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), luke);
        scn.CaptureCardWith(scn.GetDSCard("boba"), luke);
        scn.MoveCardsToDSHand(scn.GetDSCard("bounty"));
        toPhase(scn, DS, Phase.DEPLOY, 4);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("bounty")));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tarkins"), scn.GetDSCard("bounty2"));
        scn.DSUseCardAction(scn.GetDSCard("wrapped"), "into hand");
        stepUntil(scn, () -> selectable(scn, DS, scn.GetDSCard("bounty2")));
        assertFalse(selectable(scn, DS, scn.GetDSCard("tarkins")));
    }

    // ---- I Wonder Who They Found (V)

    @Test
    public void IWonderWhoTheyFound2005TextGoesToLostPileToCancelACharacterWeapon() {
        for (String id : new String[]{"1109_11o1", "1109_11o"}) {
            var scn = scenario("L:effect=" + id, "L:han=1_11", "L:luke=1_19", "D:vader=1_168", "D:saber=1_324");
            var site = scn.GetDSStartingLocation();
            var effect = scn.GetLSCard("effect");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("han"), effect);
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
            scn.DSChooseCard(scn.GetLSCard("luke"));
            stepUntil(scn, () -> offered(scn, LS, effect, "cancel weapon targeting"));
            scn.LSUseCardAction(effect, "cancel weapon targeting");
            stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
            assertFalse(scn.GetLSCard("luke").isHit());
            assertEquals(id, id.endsWith("o1") ? Zone.LOST_PILE : Zone.USED_PILE, zone(effect));
        }
    }

    @Test
    public void IWonderWhoTheyFound2005TextDoesNotCancelAStarshipWeapon() {
        for (String id : new String[]{"1109_11o1", "1109_11o"}) {
            var scn = scenario("L:effect=" + id, "L:han=1_11", "L:xwing=1_146", "L:tatooine=1_127", "D:devastator=1_301", "D:battery=1_323");
            var system = scn.GetLSCard("tatooine");
            var effect = scn.GetLSCard("effect");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
            scn.AttachCardsTo(scn.GetLSCard("han"), effect);
            scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("devastator"));
            scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("battery"));
            scn.EnsureDSForcePile(6);
            scn.DSStartBattleAndSkipToWeaponsSegment(system);
            scn.DSUseCardAction(scn.GetDSCard("battery"), "Fire");
            stepUntil(scn, () -> scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
            scn.DSChooseCard(scn.GetLSCard("xwing"));
            boolean[] asked = new boolean[1];
            stepUntil(scn, () -> (asked[0] |= offered(scn, LS, effect, "cancel weapon targeting")) || scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(id, !id.endsWith("o1"), asked[0]);
        }
    }

    // ---- Corellian Retort (V)

    @Test
    public void CorellianRetortFirstSlipAlsoProtectsAnOpponentsCorellian() {
        for (String id : new String[]{"1109_4o", "1109_4"}) {
            var scn = scenario("L:retort=" + id, "L:luke=1_19", "L:saber=1_155", "D:corellian=4_100");
            var site = scn.GetDSStartingLocation();
            var retort = scn.GetLSCard("retort");
            scn.StartGame();
            scn.MoveCardsToLSHand(retort);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("corellian"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            toPhase(scn, LS, Phase.BATTLE, 5);
            scn.LSInitiateBattle(site);
            stepUntil(scn, () -> offered(scn, LS, scn.GetLSCard("saber"), "Fire"));
            scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
            stepUntil(scn, () -> selectable(scn, LS, scn.GetDSCard("corellian")));
            scn.LSChooseCard(scn.GetDSCard("corellian"));
            boolean[] asked = new boolean[1];
            stepUntil(scn, () -> (asked[0] |= scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(retort, "Cancel weapon targeting")) || scn.AwaitingDSWeaponsSegmentActions());
            assertEquals(id, id.endsWith("o"), asked[0]);
        }
    }

    // ---- A Bright Center To The Universe (V)

    @Test
    public void ABrightCenterFirstSlipRetrievalIsFreeOfSecretPlans() {
        for (String id : new String[]{"1109_26o", "1109_26"}) {
            var scn = scenario("D:bright=" + id);
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bright"));
            assertEquals(id, id.endsWith("o"), query(scn).isForceRetrievalImmuneToSecretPlans(scn.gameState(), scn.GetDSCard("bright")));
        }
    }

    // ---- Aratech Corporation (V)

    @Test
    public void AratechCorporationFirstSlipHelpsOnlyPilotedVehicles() {
        for (String id : new String[]{"1109_27o", "1109_27"}) {
            var scn = scenario("D:aratech=" + id, "D:bike=8_169", "D:biker=8_92");
            var bike = scn.GetDSCard("bike");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bike);
            int forfeit = scn.GetForfeit(bike);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("aratech"));
            assertEquals(id, forfeit + (id.endsWith("o") ? 0 : 1), scn.GetForfeit(bike));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("biker"));
            scn.BoardAsPilot(bike, scn.GetDSCard("biker"));
            assertEquals(id, forfeit + 1, scn.GetForfeit(bike));
        }
    }

    // ---- Lieutenant Renz (V)

    @Test
    public void LieutenantRenzFirstSlipAddsToAForceDrainElsewhereOncePerGame() {
        var scn = scenario("D:renz=1109_41o", "D:eisley=1_295", "D:wallen=8_115", "D:tarl=8_114", "D:trooper=1_194", "D:vader=1_168");
        var renz = scn.GetDSCard("renz");
        var eisley = scn.GetDSCard("eisley");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(market, renz, scn.GetDSCard("wallen"), scn.GetDSCard("tarl"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(eisley, scn.GetDSCard("vader"));
        toPhase(scn, DS, Phase.CONTROL, 3);
        assertFalse(offered(scn, DS, renz, "Force drain"));
        int icons = query(scn).getForceIconCount(scn.gameState(), renz, eisley, Icon.LIGHT_FORCE);
        scn.DSForceDrainAt(eisley);
        stepUntil(scn, () -> offered(scn, DS, renz, "Add 2 to Force drain"));
        scn.DSUseCardAction(renz, "Add 2 to Force drain");
        again(scn, LS);
        assertEquals(icons + 2, scn.GetLSLostPileCount());
        scn.SkipToLSTurn();
        toPhase(scn, DS, Phase.CONTROL, 3);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(eisley);
        boolean[] again = new boolean[1];
        stepUntil(scn, () -> (again[0] |= offered(scn, DS, renz, "to Force drain")) || scn.AwaitingLSControlPhaseActions());
        assertFalse(again[0]);
        assertEquals(lost + icons, scn.GetLSLostPileCount());
    }

    // ---- Luke (V)

    @Test
    public void LukeFirstSlipIsImmuneToAttritionLessThanThree() {
        for (String id : new String[]{"1110_5o", "1110_5"}) {
            var scn = scenario("L:luke=" + id);
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            assertEquals(id, id.endsWith("o") ? 3 : 0, query(scn).getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), 0);
        }
    }
}
