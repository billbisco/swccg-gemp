// Dev-server proxy (adapted from PlayersCouncil/gemp-lotr PR #1124): everything except this app goes to a running
// Gemp server. Override the target with: GEMP_SERVER=http://host:port npm start
const target = process.env.GEMP_SERVER ?? 'http://localhost:8080';

export default {
  '/gemp-swccg-server': { target, changeOrigin: false },
  '^/gemp-swccg/(?!ng/)': { target, changeOrigin: false },
};
