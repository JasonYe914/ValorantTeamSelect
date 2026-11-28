package com.example.Valorant_Team_picker;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;

@Component //spring manages life cycle --> spring managed bean
public class PlayerService {
    @Autowired
    private final PlayerRepository playerRepository;
    private Map<<List<String>, double> agentWeighting = Map.of(
            //duelist role
            List.of("Jett", "acs"), 0.25,
            List.of("Jett", "kast"), 0.15,
            List.of("Jett", "kpr"), 0.20,
            List.of("Jett", "adr"), 0.05,
            List.of("Jett", "hs"), 0.10,

            List.of("Phoenix", "acs"), 0.25,
            List.of("Phoenix", "kast"), 0.15,
            List.of("Phoenix", "kpr"), 0.20,
            List.of("Phoenix", "adr"), 0.05,
            List.of("Phoenix", "hs"), 0.10,

            List.of("Reyna", "acs"), 0.25,
            List.of("Reyna", "kast"), 0.15,
            List.of("Reyna", "kpr"), 0.20,
            List.of("Reyna", "adr"), 0.05,
            List.of("Reyna", "hs"), 0.10,

            List.of("Raze", "acs"), 0.25,
            List.of("Raze", "kast"), 0.15,
            List.of("Raze", "kpr"), 0.20,
            List.of("Raze", "adr"), 0.05,
            List.of("Raze", "hs"), 0.10,

            List.of("Yoru", "acs"), 0.25,
            List.of("Yoru", "kast"), 0.15,
            List.of("Yoru", "kpr"), 0.20,
            List.of("Yoru", "adr"), 0.05,
            List.of("Yoru", "hs"), 0.10,

            List.of("Neon", "acs"), 0.25,
            List.of("Neon", "kast"), 0.15,
            List.of("Neon", "kpr"), 0.20,
            List.of("Neon", "adr"), 0.05,
            List.of("Neon", "hs"), 0.10,

            List.of("Iso", "acs"), 0.25,
            List.of("Iso", "kast"), 0.15,
            List.of("Iso", "kpr"), 0.20,
            List.of("Iso", "adr"), 0.05,
            List.of("Iso", "hs"), 0.10,

            List.of("Waylay", "acs"), 0.25,
            List.of("Waylay", "kast"), 0.15,
            List.of("Waylay", "kpr"), 0.20,
            List.of("Waylay", "adr"), 0.05,
            List.of("Waylay", "hs"), 0.10,

            //Initiator role
            List.of("Sova", "acs"), 0.15,
            List.of("Sova", "kast"), 0.25,
            List.of("Sova", "kpr"), 0.10,
            List.of("Sova", "adr"), 0.25,
            List.of("Sova", "hs"), 0.05,

            List.of("Breach", "acs"), 0.15,
            List.of("Breach", "kast"), 0.25,
            List.of("Breach", "kpr"), 0.10,
            List.of("Breach", "adr"), 0.25,
            List.of("Breach", "hs"), 0.05,

            List.of("Syke", "acs"), 0.15,
            List.of("Syke", "kast"), 0.25,
            List.of("Syke", "kpr"), 0.10,
            List.of("Syke", "adr"), 0.25,
            List.of("Syke", "hs"), 0.05,

            List.of("KAY/O", "acs"), 0.15,
            List.of("KAY/O", "kast"), 0.25,
            List.of("KAY/O", "kpr"), 0.10,
            List.of("KAY/O", "adr"), 0.25,
            List.of("KAY/O", "hs"), 0.05,

            List.of("Fade", "acs"), 0.15,
            List.of("Fade", "kast"), 0.25,
            List.of("Fade", "kpr"), 0.10,
            List.of("Fade", "adr"), 0.25,
            List.of("Fade", "hs"), 0.05,

            List.of("Gekko", "acs"), 0.15,
            List.of("Gekko", "kast"), 0.25,
            List.of("Gekko", "kpr"), 0.10,
            List.of("Gekko", "adr"), 0.25,
            List.of("Gekko", "hs"), 0.05,

            List.of("Tejo", "acs"), 0.15,
            List.of("Tejo", "kast"), 0.25,
            List.of("Tejo", "kpr"), 0.10,
            List.of("Tejo", "adr"), 0.25,
            List.of("Tejo", "hs"), 0.05,

            //Controllers
            List.of("Brimstone", "acs"), 0.15,
            List.of("Brimstone", "kast"), 0.30,
            List.of("Brimstone", "kpr"), 0.10,
            List.of("Brimstone", "adr"), 0.20,
            List.of("Brimstone", "hs"), 0.05,

            List.of("Viper", "acs"), 0.15,
            List.of("Viper", "kast"), 0.30,
            List.of("Viper", "kpr"), 0.10,
            List.of("Viper", "adr"), 0.20,
            List.of("Viper", "hs"), 0.05,

            List.of("Omen", "acs"), 0.15,
            List.of("Omen", "kast"), 0.30,
            List.of("Omen", "kpr"), 0.10,
            List.of("Omen", "adr"), 0.20,
            List.of("Omen", "hs"), 0.05,

            List.of("Astra", "acs"), 0.15,
            List.of("Astra", "kast"), 0.30,
            List.of("Astra", "kpr"), 0.10,
            List.of("Astra", "adr"), 0.20,
            List.of("Astra", "hs"), 0.05,

            List.of("Harbor", "acs"), 0.15,
            List.of("Harbor", "kast"), 0.30,
            List.of("Harbor", "kpr"), 0.10,
            List.of("Harbor", "adr"), 0.20,
            List.of("Harbor", "hs"), 0.05,

            List.of("Clove", "acs"), 0.15,
            List.of("Clove", "kast"), 0.30,
            List.of("Clove", "kpr"), 0.10,
            List.of("Clove", "adr"), 0.20,
            List.of("Clove", "hs"), 0.05,

            //Sentinel
            List.of("Sage", "acs"), 0.15,
            List.of("Sage", "kast"), 0.25,
            List.of("Sage", "kpr"), 0.10,
            List.of("Sage", "adr"), 0.25,
            List.of("Sage", "hs"), 0.05,

            List.of("Cypher", "acs"), 0.15,
            List.of("Cypher", "kast"), 0.25,
            List.of("Cypher", "kpr"), 0.10,
            List.of("Cypher", "adr"), 0.25,
            List.of("Cypher", "hs"), 0.05,

            List.of("Killjoy", "acs"), 0.15,
            List.of("Killjoy", "kast"), 0.25,
            List.of("Killjoy", "kpr"), 0.10,
            List.of("Killjoy", "adr"), 0.25,
            List.of("Killjoy", "hs"), 0.05,

            List.of("Chamber", "acs"), 0.15,
            List.of("Chamber", "kast"), 0.25,
            List.of("Chamber", "kpr"), 0.10,
            List.of("Chamber", "adr"), 0.25,
            List.of("Chamber", "hs"), 0.05,

            List.of("Deadlock", "acs"), 0.15,
            List.of("Deadlock", "kast"), 0.25,
            List.of("Deadlock", "kpr"), 0.10,
            List.of("Deadlock", "adr"), 0.25,
            List.of("Deadlock", "hs"), 0.05,

            List.of("Vyse", "acs"), 0.15,
            List.of("Vyse", "kast"), 0.25,
            List.of("Vyse", "kpr"), 0.10,
            List.of("Vyse", "adr"), 0.25,
            List.of("Vyse", "hs"), 0.05,

            List.of("Veto", "acs"), 0.15,
            List.of("Veto", "kast"), 0.25,
            List.of("Veto", "kpr"), 0.10,
            List.of("Veto", "adr"), 0.25,
            List.of("Veto", "hs"), 0.05,
            );

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    //returns all the players in database
    public List<Player> getPlayers(){
        return playerRepository.findAll();
    }

    //returns the players by name
    public List<Player> getPlayersByName(String name){
        //filters name checks even for lowercase
        return playerRepository.findAll().stream().filter(Player -> Player.getName().equals(name)
                || Player.getName().toLowerCase().equals(name)).collect(Collectors.toList());
    }

    //returns the players by team
    public List<Player> getPlayerByTeam(String text){
        return playerRepository.findAll().stream().filter(Player -> Player.getTeam().equals(text)
        || Player.getTeam().toLowerCase().equals(text)).collect(Collectors.toList());
    }

    //get players by agent
    public List<Player> getPlayersByAgent(String text){
        return playerRepository.findAll().stream().filter(Player -> Player.getAgent().equals(text)
                || Player.getAgent().toLowerCase().equals(text)).collect(Collectors.toList());
    }

    //get player by acs
    public List<Player> getPlayersByAcs(Float num){
        return playerRepository.findAll().stream().filter(Player -> Player.getAcs().equals(num) ||
                Player.getAcs() > num).collect(Collectors.toList());
    }

    //get player by KD
    public List<Player> getPlayersByKD(Float num){
        return playerRepository.findAll().stream().filter(Player -> Player.getKd() >= num).
                collect(Collectors.toList());

    }

    //add new player in database
    public Player addPlayer(Player player){
        if(!playerRepository.findByName(player.getName()).isPresent()){
            playerRepository.save(player);
        }
        return player;
    }

    //update player in database
    public Player updatePlayer(Player player){
        if(playerRepository.findByName(player.getName()).isPresent()){
            Player updatedPlayer = playerRepository.findByName(player.getName()).get();
            updatedPlayer.setName(player.getName());
            updatedPlayer.setTeam(player.getTeam());
            updatedPlayer.setAcs(player.getAcs());
            updatedPlayer.setKd(player.getKd());
            updatedPlayer.setK(player.getK());
            updatedPlayer.setD(player.getD());
            updatedPlayer.setA(player.getA());
            return playerRepository.save(updatedPlayer);
        }
        return player;
    }

    //calculate team score
    public int teamScore(List<Player> playerList){
        try{
            if(playerList.isEmpty()){
                System.err.println("Player list is empty");
                return 0;
            }
            int score = 0;
            for(Player p : playerList){
                score += (agentWeighting.get((p.agent, "acs")) * p.acs +
                        agentWeighting.get((p.agent, "ksat")) * p.kast +
                        agentWeighting.get((p.agent, "kpr")) * p.kpr +
                        agentWeighting.get((p.agent, "adr")) * p.adr +
                        agemtWeighting.get((p.agent, "hs")) * p.hs)
            }
            return score;
        } catch (java.lang.Exception e) {
            throw new RuntimeException(e);
        }
    }

    //deletes the player
    @Transactional
    public void deletePlayer(String name){
        playerRepository.deleteByName(name);
    }





}
